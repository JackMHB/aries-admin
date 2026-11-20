/**
 * 接口加密模块（规范 10.4.2）：浏览器原生 crypto.subtle + sm-crypto 实现
 * - 请求加密：RSA-OAEP(publicKey) 加密整包或 password 字段
 * - 响应解密：AES-GCM（crypto.subtle）/ 国密 SM4-CBC（sm-crypto），算法由 /auth/crypto-key 协商
 *
 * 🔴 密钥仅存内存（不落 localStorage）；加密开关关闭时全部直通。
 */
import { sm4 as smCrypto } from 'sm-crypto';
import { getServiceBaseURL } from '@/utils/service';

const isHttpProxy = import.meta.env.DEV && import.meta.env.VITE_HTTP_PROXY === 'Y';
const { baseURL } = getServiceBaseURL(import.meta.env, isHttpProxy);

let aesKeyBytes: Uint8Array | null = null;
let cryptoEnabled = false;
let rsaPublicKey: string | null = null;
let responseAlgorithm: 'aes' | 'sm4' = 'aes';

function base64ToBytes(b64: string): Uint8Array {
  const bin = atob(b64);
  const bytes = new Uint8Array(bin.length);
  for (let i = 0; i < bin.length; i += 1) {
    bytes[i] = bin.charCodeAt(i);
  }
  return bytes;
}

function bytesToHex(bytes: Uint8Array): string {
  return Array.from(bytes)
    .map(b => b.toString(16).padStart(2, '0'))
    .join('');
}

function hexToBytes(hex: string): Uint8Array {
  const out = new Uint8Array(hex.length / 2);
  for (let i = 0; i < out.length; i += 1) {
    out[i] = Number.parseInt(hex.slice(i * 2, i * 2 + 2), 16);
  }
  return out;
}

/** 登录成功后调用：拉取密钥协商信息（fetch 直连，避免与请求层循环依赖） */
export async function initCryptoSession() {
  try {
    // localStg 可能 JSON 序列化存储，剥离可能的引号
    const token = (localStorage.getItem('aries-admintoken') || '').replace(/^"|"$/g, '');
    const res = await fetch(`${baseURL}/api/v1/auth/crypto-key`, {
      // 🔴 禁用缓存：304 空响应体无法解析密钥
      cache: 'no-store',
      headers: token ? { Authorization: `Bearer ${token}` } : {}
    });
    const body = (await res.json()) as {
      data?: { enabled?: string; publicKey?: string; aesKey?: string; algorithm?: string };
    };
    const info = body?.data || {};
    const enabled = info.enabled === 'true';
    cryptoEnabled = enabled;
    rsaPublicKey = info.publicKey || null;
    aesKeyBytes = enabled && info.aesKey ? base64ToBytes(info.aesKey) : null;
    responseAlgorithm = enabled && info.algorithm === 'sm4' ? 'sm4' : 'aes';
  } catch {
    cryptoEnabled = false;
  }
}

export function isCryptoEnabled() {
  return cryptoEnabled && !!aesKeyBytes;
}

export function getRsaPublicKey() {
  return rsaPublicKey;
}

/** RSA-OAEP 加密（用于 password 等敏感字段） */
export async function rsaEncrypt(plain: string): Promise<string> {
  if (!rsaPublicKey) return plain;
  const spki = base64ToBytes(rsaPublicKey);
  const key = await crypto.subtle.importKey(
    'spki',
    spki as unknown as ArrayBuffer,
    { name: 'RSA-OAEP', hash: 'SHA-256' },
    false,
    ['encrypt']
  );
  const encrypted = await crypto.subtle.encrypt(
    { name: 'RSA-OAEP' },
    key,
    new TextEncoder().encode(plain) as unknown as ArrayBuffer
  );
  return btoa(String.fromCharCode(...new Uint8Array(encrypted)));
}

/**
 * 解密加密响应体：AES = Base64(IV).Base64(密文)；SM4-ECB = 纯 hex 密文
 * 与后端 EncryptResponseBodyAdvice 输出格式对应，算法按协商结果分派
 */
export async function decryptResponseData(payload: { data?: unknown }): Promise<{ data: unknown } | null> {
  if (!aesKeyBytes || typeof payload?.data !== 'string') {
    return null;
  }
  try {
    if (responseAlgorithm === 'sm4') {
      // 国密 SM4-ECB：密文为纯 hex，密钥 hex 交 sm-crypto 解密（后端 hutool SM4 输出 hex）
      const keyHex = bytesToHex(aesKeyBytes);
      const plain = smCrypto.decrypt(Array.from(hexToBytes(payload.data)), keyHex, { padding: 'pkcs#5' });
      return JSON.parse(plain) as { data: unknown };
    }
    const [ivB64, dataPart] = payload.data.split('.');
    if (!ivB64 || !dataPart) {
      console.error('❌ 密文格式错误（缺 IV 或密文段）:', payload.data.slice(0, 40));
      return null;
    }
    const key = await crypto.subtle.importKey(
      'raw',
      aesKeyBytes as unknown as ArrayBuffer,
      { name: 'AES-GCM' },
      false,
      ['decrypt']
    );
    const decrypted = await crypto.subtle.decrypt(
      { name: 'AES-GCM', iv: base64ToBytes(ivB64) as unknown as ArrayBuffer },
      key,
      base64ToBytes(dataPart) as unknown as ArrayBuffer
    );
    const json = new TextDecoder().decode(decrypted);
    return JSON.parse(json) as { data: unknown };
  } catch (e) {
    console.error('❌ 响应解密异常（算法:', responseAlgorithm, '）:', String(e));
    throw e;
  }
}
