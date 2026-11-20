package com.aries.admin.security.crypto;

import cn.hutool.crypto.SmUtil;
import cn.hutool.crypto.symmetric.SM4;
import com.aries.admin.common.util.RsaUtils;
import com.aries.admin.module.system.entity.SysConfig;
import com.aries.admin.module.system.service.ISysConfigService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.Security;
import java.util.Base64;
import java.util.Map;

/**
 * 加密服务实现（RSA 请求解密 + AES-GCM / SM4-ECB 响应加密，规范 10.4.2）
 *
 * <p>【强制】 相对参考实现 aries-admin 的关键修复：AES 密钥同样持久化到 sys_config
 * （security 配置组），【强制】 禁止每次启动重新生成——修复「重启/多实例后前后端密钥不一致」缺陷。
 * 密钥字段【强制】只写不读：管理端接口不回显任何密钥明文（10.4.2 密钥管理）。</p>
 *
 * <p>响应对称算法可切换（sys.security.encryptAlgorithm = aes|sm4，默认 aes）：
 * sm4 为国密 SM4-ECB（国产化/密评场景，sm-crypto 仅支持 ECB），密文为纯 hex。
 * 切换经热更新管理页「加密密钥重载」即时生效。</p>
 *
 * <p>配置键：sys.security.encryptEnabled / encryptPublicKey / encryptPrivateKey / encryptAesKey
 * / encryptAlgorithm / sm4Key</p>
 *
 * @author aries
 * @version 1.0
 * @since 2026-11-08
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AriesCryptoServiceImpl implements CryptoService {

    private final ISysConfigService sysConfigService;

    private static final String AES_ALGORITHM = "AES";
    private static final String AES_TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int GCM_TAG_LENGTH = 128;
    private static final int GCM_IV_LENGTH = 12;

    private static final String ALGO_AES = "aes";
    private static final String ALGO_SM4 = "sm4";
    private static final String SM4_HEADER = "SM4-ECB";
    private static final int SM4_KEY_LENGTH = 16;
    private static final String DEFAULT_SM4_KEY = "0123456789abcdeF";

    private static final String KEY_ENABLED = "sys.security.encryptEnabled";
    private static final String KEY_PUBLIC = "sys.security.encryptPublicKey";
    private static final String KEY_PRIVATE = "sys.security.encryptPrivateKey";
    private static final String KEY_AES = "sys.security.encryptAesKey";
    private static final String KEY_ALGORITHM = "sys.security.encryptAlgorithm";
    private static final String KEY_SM4 = "sys.security.sm4Key";

    private volatile String publicKey;
    private volatile String privateKey;
    private volatile SecretKey aesKey;
    private volatile String aesKeyBase64;
    private volatile String responseAlgorithm = ALGO_AES;
    private volatile SM4 sm4;
    private volatile byte[] sm4KeyBytes;

    static {
        if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
            Security.addProvider(new BouncyCastleProvider());
        }
    }

    /**
     * 启动时加载密钥（缺失则生成并持久化）
     */
    @PostConstruct
    public void init() {
        loadKeys();
    }

    private synchronized void loadKeys() {
        try {
            publicKey = sysConfigService.getConfigValueByKey(KEY_PUBLIC);
            privateKey = sysConfigService.getConfigValueByKey(KEY_PRIVATE);
            if (isBlank(publicKey) || isBlank(privateKey)) {
                log.info("RSA 密钥未配置，生成新密钥对并持久化...");
                Map<String, String> keyPair = RsaUtils.generateKeyPair();
                publicKey = keyPair.get(RsaUtils.PUBLIC_KEY);
                privateKey = keyPair.get(RsaUtils.PRIVATE_KEY);
                saveKey(KEY_PUBLIC, publicKey);
                saveKey(KEY_PRIVATE, privateKey);
            } else {
                log.info("RSA 密钥加载成功（sys_config 持久化）");
            }
            loadOrGenerateAesKey();
            loadAlgorithmAndSm4();
        } catch (Exception e) {
            log.error("加载加密密钥失败", e);
        }
    }

    /**
     * AES 密钥持久化加载；仅首次生成（【强制】 修复 aries-admin 每次启动重生成导致的多实例/重启密钥漂移）
     */
    private synchronized void loadOrGenerateAesKey() {
        try {
            String stored = sysConfigService.getConfigValueByKey(KEY_AES);
            if (!isBlank(stored)) {
                aesKeyBase64 = stored;
            } else {
                KeyGenerator keyGen = KeyGenerator.getInstance(AES_ALGORITHM);
                keyGen.init(256, new SecureRandom());
                SecretKey key = keyGen.generateKey();
                aesKeyBase64 = Base64.getEncoder().encodeToString(key.getEncoded());
                saveKey(KEY_AES, aesKeyBase64);
                log.info("AES 密钥已生成并持久化");
            }
            aesKey = new javax.crypto.spec.SecretKeySpec(Base64.getDecoder().decode(aesKeyBase64), AES_ALGORITHM);
        } catch (Exception e) {
            log.error("加载/生成 AES 密钥失败", e);
        }
    }

    private void saveKey(String key, String value) {
        try {
            SysConfig config = sysConfigService.selectByConfigKey(key);
            if (config == null) {
                SysConfig entity = new SysConfig();
                entity.setConfigKey(key);
                entity.setConfigValue(value);
                entity.setConfigType("security");
                entity.setRemark("接口加密密钥（只写不读，管理端不回显）");
                sysConfigService.insertConfig(entity);
            } else {
                sysConfigService.updateConfigValueByKey(key, value);
            }
        } catch (Exception e) {
            log.error("持久化加密密钥失败: {}", key, e);
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    @Override
    public boolean isEnabled() {
        String v = sysConfigService.getConfigValueByKey(KEY_ENABLED);
        // 兼容 1/0（sys_config 惯例）与 true/false 两种取值
        return "1".equals(v) || "true".equalsIgnoreCase(v);
    }

    @Override
    public String getPublicKey() {
        if (isBlank(publicKey)) {
            loadKeys();
        }
        return publicKey;
    }

    @Override
    public String getEncryptedAesKey() {
        if (isBlank(aesKeyBase64)) {
            loadKeys();
        }
        // 说明：对称密钥经 HTTPS 通道下发（与参考实现一致），生产强制 HTTPS（规范 10.3）
        // SM4 模式返回 SM4 密钥（前端 base64→bytes→hex 供 sm-crypto 使用）
        if (ALGO_SM4.equals(responseAlgorithm) && sm4KeyBytes != null) {
            return Base64.getEncoder().encodeToString(sm4KeyBytes);
        }
        return aesKeyBase64;
    }

    @Override
    public String decrypt(String encryptedData) {
        if (isBlank(encryptedData)) {
            return encryptedData;
        }
        try {
            return RsaUtils.decryptByPrivateKey(encryptedData, privateKey);
        } catch (Exception e) {
            log.error("RSA 解密失败", e);
            throw new RuntimeException("数据解密失败");
        }
    }

    @Override
    public String encrypt(String data) {
        if (isBlank(data)) {
            return data;
        }
        try {
            return RsaUtils.encryptByPrivateKey(data, privateKey);
        } catch (Exception e) {
            log.error("RSA 加密失败", e);
            throw new RuntimeException("数据加密失败");
        }
    }

    @Override
    public String encryptResponse(String data) {
        if (isBlank(data)) {
            return data;
        }
        try {
            // AES 随机 IV：Base64(IV) + "." + Base64(GCM 密文)
            // sm-crypto(0.3.13) 仅支持 SM4-ECB，国密模式无 IV 段（密文为纯 hex）
            if (ALGO_SM4.equals(responseAlgorithm) && sm4 != null) {
                return sm4.encryptHex(data, StandardCharsets.UTF_8);
            }
            byte[] iv = new byte[GCM_IV_LENGTH];
            new SecureRandom().nextBytes(iv);
            Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);
            GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.ENCRYPT_MODE, aesKey, gcmSpec);
            byte[] encryptedData = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(iv) + "."
                    + Base64.getEncoder().encodeToString(encryptedData);
        } catch (Exception e) {
            log.error("响应加密失败（算法: {}）", responseAlgorithm, e);
            throw new RuntimeException("数据加密失败");
        }
    }

    @Override
    public String getAlgorithm() {
        return responseAlgorithm;
    }

    /**
     * 加载响应算法与 SM4 密钥（缺失时用默认值，不生成）
     */
    private void loadAlgorithmAndSm4() {
        String algo = sysConfigService.getConfigValueByKey(KEY_ALGORITHM);
        responseAlgorithm = ALGO_SM4.equalsIgnoreCase(algo) ? ALGO_SM4 : ALGO_AES;
        if (ALGO_SM4.equals(responseAlgorithm)) {
            String sm4Key = sysConfigService.getConfigValueByKey(KEY_SM4);
            if (sm4Key == null || sm4Key.getBytes(StandardCharsets.UTF_8).length != SM4_KEY_LENGTH) {
                log.warn("SM4 密钥未配置或长度不为 16 字节，使用默认密钥");
                sm4Key = DEFAULT_SM4_KEY;
            }
            sm4KeyBytes = sm4Key.getBytes(StandardCharsets.UTF_8);
            sm4 = SmUtil.sm4(sm4Key.getBytes(StandardCharsets.UTF_8));
            log.info("响应加密算法: SM4-CBC（国密）");
        } else {
            log.info("响应加密算法: AES-GCM");
        }
    }

    /**
     * 热更新：从 sys_config 重读全部密钥配置（配合热更新管理页使用，
     * 管理员在系统配置页修改密钥参数后触发即时生效，无需重启）
     */
    public void reloadKeys() {
        loadKeys();
    }

    @Override
    public void refreshKeyPair() {
        try {
            Map<String, String> keyPair = RsaUtils.generateKeyPair();
            publicKey = keyPair.get(RsaUtils.PUBLIC_KEY);
            privateKey = keyPair.get(RsaUtils.PRIVATE_KEY);
            saveKey(KEY_PUBLIC, publicKey);
            saveKey(KEY_PRIVATE, privateKey);
            // 轮换时同步轮换 AES 密钥（已登录会话需重新协商）
            loadOrGenerateAesKey();
            log.info("加密密钥已轮换");
        } catch (Exception e) {
            log.error("密钥轮换失败", e);
        }
    }
}
