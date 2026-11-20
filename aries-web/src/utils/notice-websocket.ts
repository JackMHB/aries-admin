/**
 * 站内通知 WebSocket 客户端：连接 /ws/notify，接收发布通知的实时推送。
 * - 握手认证：token 走查询参数（WebSocketAuthInterceptor 支持 Authorization 头或 token 参数，
 *   浏览器 WebSocket 无法自定义请求头，故用查询参数）
 * - 心跳保活：30s 发送 ping，防止代理/网关空闲断连
 * - 断线重连：固定 5s 间隔（握手 401 时停止重连，等待页面刷新重新登录协商）
 */
type MessageHandler = (payload: { noticeType: string; title: string; noticeId: string }) => void;

let ws: WebSocket | null = null;
let heartbeatTimer: ReturnType<typeof setInterval> | null = null;
let reconnectTimer: ReturnType<typeof setTimeout> | null = null;
let handlers: MessageHandler[] = [];
let stopped = false;

function buildWsUrl(token: string): string {
  const proto = window.location.protocol === 'https:' ? 'wss' : 'ws';
  // dev：浏览器 WS 直连后端 8080（vite 的 ws 代理转发 upgrade 存在兼容问题）；
  // prod：同源直连（前端静态资源与后端同域部署），后端 allowed-origins=* 放行
  const wsHost = import.meta.env.DEV ? 'localhost:8080' : window.location.host;
  return `${proto}://${wsHost}/ws/notify?token=${encodeURIComponent(token)}`;
}

function getRawToken(): string {
  return (localStorage.getItem('aries-admintoken') || '').replace(/^"|"$/g, '');
}

function startHeartbeat() {
  stopHeartbeat();
  heartbeatTimer = setInterval(() => {
    if (ws && ws.readyState === WebSocket.OPEN) {
      ws.send('ping');
    }
  }, 30_000);
}

function stopHeartbeat() {
  if (heartbeatTimer) {
    clearInterval(heartbeatTimer);
    heartbeatTimer = null;
  }
}

function scheduleReconnect() {
  if (stopped) return;
  if (reconnectTimer) clearTimeout(reconnectTimer);
  reconnectTimer = setTimeout(connect, 5000);
}

/** 建立通知 WS 连接（幂等：已连接/连接中则跳过） */
export function connectNoticeWebSocket() {
  const token = getRawToken();
  if (!token || stopped) return;
  if (ws && (ws.readyState === WebSocket.OPEN || ws.readyState === WebSocket.CONNECTING)) return;

  try {
    ws = new WebSocket(buildWsUrl(token));
  } catch (e) {
    scheduleReconnect();
    return;
  }

  ws.onopen = () => {
    startHeartbeat();
  };

  ws.onmessage = event => {
    if (event.data === 'pong' || !event.data) return;
    // 后端广播格式：类型|标题|通知ID
    const [noticeType = '', title = '', noticeId = ''] = String(event.data).split('|');
    handlers.forEach(handler => {
      try {
        handler({ noticeType, title, noticeId });
      } catch (e) {
        // 单个回调异常不影响其他
      }
    });
  };

  ws.onclose = () => {
    stopHeartbeat();
    scheduleReconnect();
  };

  ws.onerror = () => {
    ws?.close();
  };
}

/** 注册通知消息处理器，返回取消注册函数 */
export function onNoticeMessage(handler: MessageHandler) {
  handlers.push(handler);
  return () => {
    handlers = handlers.filter(h => h !== handler);
  };
}

/** 停止连接（登出时调用） */
export function stopNoticeWebSocket() {
  stopped = true;
  stopHeartbeat();
  if (reconnectTimer) {
    clearTimeout(reconnectTimer);
    reconnectTimer = null;
  }
  ws?.close();
  ws = null;
}

/** 登录后恢复推送（重置 stopped 标记并重连） */
export function resumeNoticeWebSocket() {
  stopped = false;
  connectNoticeWebSocket();
}
