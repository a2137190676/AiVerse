/* 下载源守卫：首次点击由服务器探测 GitCode 文件；成功才记住永久状态，失败走 gh.aivapp.cn 备用链接。 */
(function () {
  'use strict';

  var STORAGE_KEY = 'aiverse_gitcode_ok_v1';
  var GITCODE_RE = /^https:\/\/gitcode\.com\/aiverse\/aiverse\/releases\/download\/([^\/?#]+)\/([^\/?#]+)(?:[?#].*)?$/i;
  var GITHUB_RELEASE_BASE = 'https://github.com/yhdmgf/AiVerse/releases/download/';
  var FALLBACK_BASE = 'https://gh.aivapp.cn/?url=';
  var CHECK_URL = '/download-check.php';

  function isVerified() {
    try { return localStorage.getItem(STORAGE_KEY) === '1'; } catch (e) { return false; }
  }

  function markVerified() {
    try { localStorage.setItem(STORAGE_KEY, '1'); } catch (e) {}
  }

  function fallbackUrl(tag, name) {
    var gh = GITHUB_RELEASE_BASE + encodeURIComponent(tag) + '/' + encodeURIComponent(name);
    return FALLBACK_BASE + encodeURIComponent(gh);
  }

  function loadingPage(win) {
    if (!win) return;
    try {
      win.document.open();
      win.document.write('<!doctype html><html><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>正在检测下载源…</title></head><body style="margin:0;padding:32px 24px;font:15px/1.7 system-ui,-apple-system,sans-serif;color:#555;background:#f7f8f7">正在检测下载源，请稍候…</body></html>');
      win.document.close();
    } catch (e) {}
  }

  document.addEventListener('click', function (e) {
    if (e.defaultPrevented || e.button !== 0 || e.metaKey || e.ctrlKey || e.shiftKey || e.altKey) return;

    var el = e.target;
    if (el && el.nodeType !== 1) el = el.parentElement;
    var a = el && el.closest ? el.closest('a[href]') : null;
    if (!a) return;

    var href = a.getAttribute('href') || '';
    var m = GITCODE_RE.exec(href);
    if (!m) return;

    // 已经通过探测：以后所有版本直接走 GitCode，不再检测。
    if (isVerified()) return;

    e.preventDefault();

    var tag, name;
    try {
      tag = decodeURIComponent(m[1]);
      name = decodeURIComponent(m[2]);
    } catch (err) {
      tag = m[1];
      name = m[2];
    }

    var fallback = fallbackUrl(tag, name);

    // 在用户点击的同步阶段先开新标签页，避免异步检测后被弹窗拦截。
    var targetWin = null;
    try {
      targetWin = window.open('', '_blank');
      if (targetWin) {
        targetWin.opener = null;
        loadingPage(targetWin);
      }
    } catch (err) {}

    var navigated = false;
    function go(url) {
      if (navigated) return;
      navigated = true;
      if (targetWin && !targetWin.closed) {
        try {
          targetWin.location.href = url;
          return;
        } catch (err) {}
      }
      window.location.href = url;
    }

    var controller = typeof AbortController !== 'undefined' ? new AbortController() : null;
    var timer = setTimeout(function () {
      if (controller) controller.abort();
    }, 14000);

    var reqUrl = CHECK_URL + '?tag=' + encodeURIComponent(tag) + '&name=' + encodeURIComponent(name);
    var opts = { cache: 'no-store', credentials: 'omit' };
    if (controller) opts.signal = controller.signal;

    fetch(reqUrl, opts)
      .then(function (r) {
        if (!r.ok) throw new Error('HTTP ' + r.status);
        return r.json();
      })
      .then(function (data) {
        clearTimeout(timer);
        if (data && data.ok === true) {
          markVerified();
          go(href);
        } else {
          go(fallback);
        }
      })
      .catch(function () {
        clearTimeout(timer);
        go(fallback);
      });
  }, true);
})();