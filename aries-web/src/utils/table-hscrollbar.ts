/**
 * 表格常驻横向滚动条
 *
 * 背景：Chromium 121+ 默认启用 Fluent overlay 滚动条，原生横向滚动条
 * 仅在滚动瞬间浮现且 ::-webkit-scrollbar 定制被忽略，表格列被截断时
 * 用户找不到可拖动的滚动条。此处为所有 .ant-table-content 注入自绘
 * 的常驻滚动条（可拖拽 / 可点击跳转 / 与原生滚动双向同步）。
 */

const CLS_HOST = 'table-hscrollbar-host';
const CLS_BAR = 'table-hscrollbar';
const CLS_THUMB = 'table-hscrollbar-thumb';

function createBar(content: HTMLElement) {
  const bar = document.createElement('div');
  bar.className = CLS_BAR;
  const thumb = document.createElement('div');
  thumb.className = CLS_THUMB;
  bar.appendChild(thumb);

  // 挂到 content 的父级（ant-table-container），避开表格自身滚动区域
  const host = content.parentElement;
  if (!host) return;
  host.appendChild(bar);

  const sync = () => {
    const { scrollWidth, clientWidth, scrollLeft } = content;
    const overflow = scrollWidth - clientWidth;
    if (overflow <= 1) {
      bar.style.display = 'none';
      return;
    }
    bar.style.display = 'block';
    // bar 宽度随内容撑满，thumb 比例 = 视口/内容
    const trackW = bar.clientWidth;
    const thumbW = Math.max((clientWidth / scrollWidth) * trackW, 32);
    const maxScroll = overflow;
    const maxThumb = trackW - thumbW;
    thumb.style.width = `${thumbW}px`;
    thumb.style.transform = `translateX(${maxScroll > 0 ? (scrollLeft / maxScroll) * maxThumb : 0}px)`;
  };

  content.addEventListener('scroll', sync, { passive: true });
  const ro = new ResizeObserver(sync);
  ro.observe(content);
  ro.observe(content.querySelector('table') || content);
  sync();

  // 拖拽 thumb
  let dragging = false;
  let startX = 0;
  let startScrollLeft = 0;
  thumb.addEventListener('pointerdown', e => {
    dragging = true;
    startX = e.clientX;
    startScrollLeft = content.scrollLeft;
    thumb.setPointerCapture(e.pointerId);
    e.preventDefault();
  });
  thumb.addEventListener('pointermove', e => {
    if (!dragging) return;
    const overflow = content.scrollWidth - content.clientWidth;
    const maxThumb = bar.clientWidth - thumb.getBoundingClientRect().width;
    const ratio = maxThumb > 0 ? (e.clientX - startX) / maxThumb : 0;
    content.scrollLeft = startScrollLeft + ratio * overflow;
  });
  thumb.addEventListener('pointerup', () => {
    dragging = false;
  });

  // 点击 track 跳转（翻页式滚动）
  bar.addEventListener('pointerdown', e => {
    if (e.target !== bar) return;
    const rect = bar.getBoundingClientRect();
    const overflow = content.scrollWidth - content.clientWidth;
    const ratio = (e.clientX - rect.left) / rect.width;
    content.scrollTo({ left: ratio * overflow, behavior: 'smooth' });
  });

  (bar as any)._sync = sync;
}

/** 扫描并初始化未处理的表格内容容器（.ant-table-content 普通表格 / .ant-table-body 固定表头表格） */
function scan(root: ParentNode) {
  root.querySelectorAll('.ant-table-content, .ant-table-body').forEach(content => {
    const host = content.parentElement;
    if (!host || host.classList.contains(CLS_HOST)) return;
    host.classList.add(CLS_HOST);
    host.style.position = host.style.position || 'relative';
    createBar(content as HTMLElement);
  });
}

export function initTableHScrollbar() {
  scan(document.body);
  // 动态出现的表格（页签切换 / 抽屉内表格）
  const mo = new MutationObserver(muts => {
    for (const m of muts) {
      m.addedNodes.forEach(n => {
        if (n.nodeType !== 1) return;
        const el = n as Element;
        if (el.matches('.ant-table-content, .ant-table-body')) scan(el.parentElement as ParentNode);
        else if (el.querySelector?.('.ant-table-content, .ant-table-body')) scan(el);
      });
    }
  });
  mo.observe(document.body, { childList: true, subtree: true });

  // 兜底：周期性补扫 + 强制同步（覆盖 ResizeObserver 漏报、keep-alive 激活等时序）
  setInterval(() => {
    scan(document.body);
    document.querySelectorAll('.table-hscrollbar').forEach(bar => {
      const sync = (bar as any)._sync as (() => void) | undefined;
      sync?.();
    });
  }, 1000);
}