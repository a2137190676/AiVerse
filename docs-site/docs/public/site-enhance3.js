/* AiVerse 站点增强（全站所有 VitePress 页面生效）
 * 1. 移动菜单注入「返回首页」+「中英文切换」（菜单底部，全站统一）
 * 2. 文案随当前语言本地化（英文站显示 Home/Menu/简体中文）
 * 3. 语言切换指向「当前页对应语言版本」，不存在(404)则回退该语言首页
 * 4. 下载页版本通道/下载源切换淡入过渡
 * 5. 英文页侧边栏/顶部导航全量补全（对齐中文：6 组 guide + 4 组 advanced）
 */
(function () {
  /* ---- 语言检测 ---- */
  var path = location.pathname;
  var isEn = /^\/en(\/|$)/.test(path);
  var CUR = isEn ? 'en' : 'zh';
  var TARGET = isEn ? 'zh' : 'en';

  /* ---- 英文侧边栏 / 顶部导航全量配置（对齐中文） ----
   * VitePress 客户端 hydrate 用 __VP_SITE_DATA__.themeConfig.sidebar 渲染侧边栏。
   * 本脚本在 Vue 模块脚本（defer）之前同步执行，此时改写 __VP_SITE_DATA__
   * 可让所有英文页用完整数据重建侧边栏与顶部导航，无需逐页改 HTML。
   * 注：本对象需与 docs-site/scripts/en_sidebar_config.json 保持一致。 */
  var EN_NAV = [
    { text: 'Guide', link: '/en/guide?k=guide', activeMatch: '/en/guide' },
    { text: 'Advanced', link: '/en/guide?k=advanced', activeMatch: '/en/advanced/' },
    { text: 'Download', link: '/en/download' },
    { text: 'User Agreement', link: '/en/terms' },
    { text: 'Privacy', link: '/en/privacy' }
  ];
  var EN_SIDEBAR = {
    '/en/guide/': [
      { text: 'Getting Started', items: [
        { text: 'Quick Start', link: '/en/guide/quick-start' },
        { text: 'Feature Overview', link: '/en/guide/overview' },
        { text: 'Free Vendors', link: '/en/guide/free-providers' }
      ]},
      { text: 'Core Workflows', items: [
        { text: 'Chat Interface Tour', link: '/en/guide/chat' },
        { text: 'Roles', link: '/en/guide/roles' },
        { text: 'Four Modes (Build / Plan / Auto / Expert)', link: '/en/guide/modes' },
        { text: 'Session Goal', link: '/en/guide/goal' },
        { text: 'Checkpoints & Undo', link: '/en/guide/checkpoint' },
        { text: 'Terminal', link: '/en/guide/terminal' },
        { text: 'Built-in Browser', link: '/en/guide/browser' },
        { text: 'File Browsing & Code Editing', link: '/en/guide/files' },
        { text: 'Git Version Control', link: '/en/guide/git' },
        { text: 'Tablet & Large Screen', link: '/en/guide/tablet' }
      ]},
      { text: 'Models & Usage', items: [
        { text: 'AI Vendors & Models', link: '/en/guide/providers' },
        { text: 'Default & Dedicated Models', link: '/en/guide/default-models' },
        { text: 'Token Stats & Cost', link: '/en/guide/token-stats' }
      ]},
      { text: 'Runtime Environment', items: [
        { text: 'Container & Images', link: '/en/guide/container' },
        { text: 'Remote SSH Mode', link: '/en/guide/remote-ssh' },
        { text: 'Workspace Sync', link: '/en/guide/sync' },
        { text: 'Network Proxy', link: '/en/guide/proxy' }
      ]},
      { text: 'Extensions', items: [
        { text: 'MCP Servers', link: '/en/guide/mcp' },
        { text: 'Skills', link: '/en/guide/skills' },
        { text: 'Subagents', link: '/en/guide/subagent' },
        { text: 'Shizuku Tools', link: '/en/guide/shizuku' },
        { text: 'Custom Prompts', link: '/en/guide/custom-prompts' },
        { text: 'Memory & Project Rules', link: '/en/guide/memory' },
        { text: 'Plugin Install & Use', link: '/en/guide/scripts' }
      ]},
      { text: 'Settings & Maintenance', items: [
        { text: 'General Settings', link: '/en/guide/general' },
        { text: 'Appearance & Language', link: '/en/guide/appearance' },
        { text: 'Text-to-Speech', link: '/en/guide/tts' },
        { text: 'Tool Authorization', link: '/en/guide/permissions' },
        { text: 'System Permissions', link: '/en/guide/app-permissions' },
        { text: 'Background Run', link: '/en/guide/background-run' },
        { text: 'Logs & Troubleshooting', link: '/en/guide/logs' },
        { text: 'Common Error Messages', link: '/en/guide/error-codes' },
        { text: 'Storage', link: '/en/guide/storage' },
        { text: 'Backup & Restore', link: '/en/guide/backup' },
        { text: 'About & Updates', link: '/en/guide/about' },
        { text: 'User Agreement', link: '/en/terms' },
        { text: 'Privacy Policy', link: '/en/privacy' }
      ]}
    ],
    '/en/advanced/': [
      { text: 'Environment Setup', items: [
        { text: 'Build Android Apps in the Container', link: '/en/advanced/build-android-app' },
        { text: 'Build Flutter Apps in the Container', link: '/en/advanced/build-flutter-app' },
        { text: 'Build a Flutter Release APK in the Container', link: '/en/advanced/build-flutter-release' },
        { text: 'Install Playwright Browser Automation', link: '/en/advanced/playwright-mcp' }
      ]},
      { text: 'Device Debugging', items: [
        { text: 'Debug Other Devices over Wireless adb', link: '/en/advanced/adb-wireless-debug' }
      ]},
      { text: 'Models & Reasoning', items: [
        { text: 'Thinking Effort & Disabling Thinking', link: '/en/advanced/reasoning-modes' }
      ]},
      { text: 'Extension Development', items: [
        { text: 'Custom Dashboard Cards', link: '/en/advanced/dashboard-cards' },
        { text: 'Plugin Development', collapsed: false, items: [
          { text: 'Overview', link: '/en/advanced/plugin' },
          { text: 'Install, Packaging & Troubleshooting', link: '/en/advanced/plugin/start' },
          { text: 'Toolchain, SDK & Sample Plugins', link: '/en/advanced/plugin/sdk' },
          { text: 'Manifest Fields & Contribution Types', link: '/en/advanced/plugin/manifest' },
          { text: 'Contributions & Authorization Declarations', link: '/en/advanced/plugin/contributions' },
          { text: 'Runtime Protocol & Delegated Execution', link: '/en/advanced/plugin/runtime' },
          { text: 'Process-side host.* API', link: '/en/advanced/plugin/host-api' },
          { text: 'Page Bridge & Slot Entries', link: '/en/advanced/plugin/page' },
          { text: 'Lifecycle Hooks', link: '/en/advanced/plugin/hooks' },
          { text: 'External Session Source Protocol', link: '/en/advanced/plugin/session' }
        ]}
      ]}
    ]
  };

  /* 英文页存在缺正文页时，侧边栏链接指向对应中文页（避免 404）。
   * 键为英文路径，值为中文路径；生成对应英文页后从本表移除即自动指向英文页。 */
  var EN_MISSING_FALLBACK = {};

  var curPath = normalize(path).replace(/\/$/, '');

  function esc(s) {
    return ('' + s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
  }
  function linkFor(item) {
    var fb = EN_MISSING_FALLBACK[item.link];
    /* 缺英文正文的条目临时指向中文页；target=_blank 让 VitePress 路由放行为整页跳转（避免 SPA 404） */
    return fb ? { href: fb, external: true } : { href: item.link, external: false };
  }
  function isActive(link) {
    return normalize(link) === curPath;
  }

  /* 生成单个侧边栏条目（level-1 链接项），复刻 VitePress DOM 结构以沿用其样式 */
  function sidebarItemHtml(item) {
    var active = isActive(item.link);
    var L = linkFor(item);
    return '<div class="VPSidebarItem level-1 is-link' + (active ? ' is-active' : '') + '">' +
      '<div class="item"><div class="indicator"></div>' +
      '<a class="VPLink link link' + (L.external ? ' vp-external-link-icon' : '') + '" href="' + esc(L.href) + '"' +
      (L.external ? ' target="_top"' : '') + '>' +
      '<p class="text">' + esc(item.text) + '</p></a></div></div>';
  }

  /* 生成一个分组（level-0），激活分组加 has-active */
  function sidebarGroupHtml(group) {
    var anyActive = (group.items || []).some(function (it) { return isActive(it.link); });
    var inner = (group.items || []).map(sidebarItemHtml).join('');
    return '<div class="no-transition group"><section class="VPSidebarItem level-0' +
      (anyActive ? ' has-active' : '') + '">' +
      '<div class="item" role="button" tabindex="0"><div class="indicator"></div>' +
      '<h2 class="text">' + esc(group.text) + '</h2></div>' +
      '<div class="items">' + inner + '</div></section></div>';
  }

  /* 重建英文侧边栏：hydrate 后 Vue 已接管预渲染 DOM，直接重写 .VPSidebarNav 内容 */
  function rebuildEnSidebar() {
    if (!isEn) return;
    var nav = document.getElementById('VPSidebarNav');
    if (!nav) return;
    var base = curPath.indexOf('/en/advanced/') === 0 ? '/en/advanced/' : '/en/guide/';
    var groups = EN_SIDEBAR[base] || EN_SIDEBAR['/en/guide/'];
    nav.innerHTML = '<span class="visually-hidden" id="sidebar-aria-label"> Sidebar Navigation </span>' +
      groups.map(sidebarGroupHtml).join('');
  }

  /* 重建英文顶部导航菜单（补 Advanced 入口） */
  function rebuildEnNavMenu() {
    if (!isEn) return;
    var menu = document.querySelector('.VPNavBarMenu.menu');
    if (!menu) return;
    menu.innerHTML = '<span id="main-nav-aria-label" class="visually-hidden"> Main Navigation </span>' +
      EN_NAV.map(function (n) {
        var external = /^https?:/.test(n.link);
        var active = n.activeMatch && curPath.indexOf(n.activeMatch) === 0;
        return '<a class="VPLink link VPNavBarMenuLink' + (active ? ' active' : '') +
          (external ? ' vp-external-link-icon' : '') + '" href="' + esc(n.link) + '"' +
          (external ? ' target="_blank" rel="noreferrer"' : ' tabindex="0"') + '>' +
          '<span>' + esc(n.text) + '</span></a>';
      }).join('');
  }

  function normalize(p) {
    p = ('' + p).replace(/index\.html$/, '').replace(/\.html$/, '');
    if (p.length > 1 && p.charAt(p.length - 1) === '/') p = p.slice(0, -1);
    return p;
  }
  function langHome(lang) { return lang === 'en' ? '/en' : '/'; }

  /* 计算目标语言对应页；已在目标语言返回 null */
  function computeTarget(lang) {
    if (lang === CUR) return null;
    var p = normalize(path), t;
    if (lang === 'en') {
      t = isEn ? p : (p === '/' ? '/en' : '/en' + p);
      if (!/^\/en/.test(t)) t = '/en' + (t.charAt(0) === '/' ? t : '/' + t);
    } else {
      t = isEn ? (p.replace(/^\/en/, '') || '/') : p;
    }
    t = normalize(t);
    return t === '' ? langHome(lang) : t;
  }

  /* 跳转目标语言页；不存在(404)回退该语言首页 */
  function goTarget(lang) {
    var t = computeTarget(lang);
    if (t === null) return;
    fetch(t, { method: 'GET', cache: 'no-store' })
      .then(function (r) { location.href = (r && r.ok) ? t : langHome(lang); })
      .catch(function () { location.href = langHome(lang); });
  }
  function goHome() { location.href = langHome(CUR); }

/* ---- v3 移动端右上角菜单：图标 + 双语主副标签 + 底部语言切换 ----
   * 结构：.v-mobile-menu > .v-mobile-mask + .v-mobile-panel >
   *       .v-mobile-head(.v-mobile-brand > .v-mobile-logo + .v-mobile-brandtxt + button.v-mobile-close)
   *       + nav.v-mobile-nav > a.v-m-route × N
   *       + .v-mobile-foot > a.v-mobile-lang
   * 样式全部在 docs/public/custom-app.css 的 v3.4 段；本处只负责 DOM 与交互。 */
  var MIC = {
    home: '<svg viewBox="0 0 24 24"><path d="M4 11 12 4l8 7"/><path d="M6 10v9.5h12V10"/><path d="M10 19.5v-5h4v5"/></svg>',
    book: '<svg viewBox="0 0 24 24"><path d="M5 4.5A2 2 0 0 1 7 2.5h12v15H7a2 2 0 0 0-2 2z"/><path d="M5 19.5a2 2 0 0 0 2 2h12v-4"/></svg>',
    terminal: '<svg viewBox="0 0 24 24"><rect x="3" y="4" width="18" height="16" rx="2.6"/><path d="m7 9 3 3-3 3"/><path d="M13 15h4"/></svg>',
    layers: '<svg viewBox="0 0 24 24"><path d="m12 3.5 8.5 4.5-8.5 4.5L3.5 8z"/><path d="m3.5 12.5 8.5 4.5 8.5-4.5"/><path d="m3.5 16.5 8.5 4.5 8.5-4.5"/></svg>',
    download: '<svg viewBox="0 0 24 24"><path d="M12 4v11"/><path d="m7.5 11 4.5 4.5 4.5-4.5"/><path d="M5 20h14"/></svg>',
    file: '<svg viewBox="0 0 24 24"><path d="M6.5 3h7.5l4 4v14h-11.5z"/><path d="M14 3v4h4"/><path d="M9 12h6M9 16h6"/></svg>',
    shield: '<svg viewBox="0 0 24 24"><path d="M12 3 5 6v6c0 4.4 2.9 7.4 7 9 4.1-1.6 7-4.6 7-9V6z"/><path d="m9 12 2 2 4-4"/></svg>',
    link: '<svg viewBox="0 0 24 24"><path d="M10 14a4 4 0 0 0 5.6 0l3-3a4 4 0 0 0-5.6-5.6l-1 1"/><path d="M14 10a4 4 0 0 0-5.6 0l-3 3a4 4 0 0 0 5.6 5.6l1-1"/></svg>',
    globe: '<svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="9"/><path d="M3 12h18"/><ellipse cx="12" cy="12" rx="4" ry="9"/></svg>',
    chev: '<svg viewBox="0 0 24 24"><path d="m9 6 6 6-6 6"/></svg>',
    close: '<svg viewBox="0 0 24 24"><path d="M6 6l12 12M18 6 6 18"/></svg>',
    sun: '<svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="4"/><path d="M12 2.5v2.2M12 19.3v2.2M4.6 4.6l1.6 1.6M17.8 17.8l1.6 1.6M2.5 12h2.2M19.3 12h2.2M4.6 19.4l1.6-1.6M17.8 6.2l1.6-1.6"/></svg>',
    moon: '<svg viewBox="0 0 24 24"><path d="M20 14.5A8.2 8.2 0 0 1 9.5 4a8.5 8.5 0 1 0 10.5 10.5z"/></svg>'
  };
  /* 已知路由 → [图标, 中文名, 英文名]；没命中的外链/其他页面走 link 图标、不显示副标 */
  var ROUTE_META = [
    { re: /^\/(en)?$/, ic: 'home', zh: '返回首页', en: 'Home' },
    { re: /^\/(en\/)?guide$/, ic: 'book', zh: '使用手册', en: 'Guide' },
    { re: /^\/(en\/)?advanced\//, ic: 'terminal', zh: '进阶教程', en: 'Advanced' },
    { re: /^\/(en\/)?download$/, ic: 'download', zh: '下载', en: 'Download' },
    { re: /^\/(en\/)?versions$/, ic: 'layers', zh: '全部版本', en: 'All releases' },
    { re: /^\/(en\/)?terms$/, ic: 'file', zh: '用户协议', en: 'User Agreement' },
    { re: /^\/(en\/)?privacy$/, ic: 'shield', zh: '隐私政策', en: 'Privacy' }
  ];
  function normHref(h) {
    h = ('' + h).replace(/^https?:\/\/[^/]+/i, '').replace(/[?#].*$/, '').replace(/index\.html$/, '').replace(/\.html$/, '');
    if (h.length > 1 && h.charAt(h.length - 1) === '/') h = h.slice(0, -1);
    return h || '/';
  }
  function routeMeta(href) {
    var h = normHref(href);
    if (h === '/guide' && /[?&]k=advanced/.test('' + href)) {
      return { ic: 'terminal', zh: '进阶教程', en: 'Advanced' };
    }
    for (var i = 0; i < ROUTE_META.length; i++) if (ROUTE_META[i].re.test(h)) return ROUTE_META[i];
    return null;
  }
  function isActiveRoute(href) {
    var h = normHref(href), p = normHref(location.pathname);
    if (h === '/') return p === '/';
    if (h === '/en') return p === '/en';
    if (h === '/guide' && /[?&]k=advanced/.test('' + href)) {
      return /^\/(en\/)?advanced(\/|$)/.test(p) || (/^\/(en\/)?guide$/.test(p) && /[?&]k=advanced/.test(location.search));
    }
    if (h === '/guide') return /^\/(en\/)?guide(\/|$)/.test(p) && !/[?&]k=advanced/.test(location.search);
    return p === h || p.indexOf(h + '/') === 0;
  }
  function rowHtml(href, label) {
    var meta = routeMeta(href);
    var ic = meta ? meta.ic : 'link';
    /* 双语副标：中文站主标签中文、副标英文；英文站反过来 */
    var sub = meta ? (isEn ? meta.zh : meta.en) : '';
    var ext = /^https?:/i.test(href);
    return '<a class="v-m-route' + (isActiveRoute(href) ? ' is-active' : '') + '" href="' + esc(href) + '"' + (ext ? ' target="_blank" rel="noreferrer"' : '') + '>'
      + '<span class="v-m-ic" aria-hidden="true">' + (MIC[ic] || MIC.link) + '</span>'
      + '<span class="v-m-tx"><span class="v-m-main">' + esc(label) + '</span>' + (sub ? '<span class="v-m-sub">' + esc(sub) + '</span>' : '') + '</span>'
      + '<span class="v-m-chev" aria-hidden="true">' + MIC.chev + '</span></a>';
  }
  function addHome() { /* v3：首页项由 fillMobileNav 统一生成；保留空函数仅为兼容 run() 的调用顺序 */ }

  /* 新官网静态页路由映射：顶部/抽屉导航统一走无尾斜杠页面，并整页跳转 */
  function mapNavLink(h, text) {
    var t = (text || '').trim();
    if (/^(使用手册|Guide)$/i.test(t)) return isEn ? '/en/guide?k=guide' : '/guide?k=guide';
    if (/^(进阶教程|Advanced)$/i.test(t)) return isEn ? '/en/guide?k=advanced' : '/guide?k=advanced';
    if (/^(返回首页|Home)$/i.test(t)) return isEn ? '/en' : '/';
    h = ('' + h).replace(/\/$/, '') || '/';
    if (h === '/en/download' || h === '/download') return h;
    return h;
  }
  function fixTopNavLinks() {
    var links = document.querySelectorAll('.VPNavBarMenu a[href]');
    for (var i = 0; i < links.length; i++) {
      var a = links[i], t = (a.textContent || '').trim(), old = a.getAttribute('href');
      var nh = mapNavLink(old, t);
      if (nh && nh !== old) a.setAttribute('href', nh);
    }
  }

  /* 重建抽屉里的导航列表（含首页项）。可重复调用：路由切换后刷新激活态 */
  function fillMobileNav(menu) {
    var mnav = menu.querySelector('.v-mobile-nav');
    if (!mnav) return;
    mnav.innerHTML = '';
    var homeHref = isEn ? '/en' : '/';
    mnav.insertAdjacentHTML('beforeend', rowHtml(homeHref, isEn ? 'Home' : '返回首页'));
    var seen = {};
    seen[homeHref] = 1;
    seen[normHref(homeHref)] = 1;
    function add(href, text) {
      if (!href || href === '#' || seen[href]) return;
      seen[href] = 1;
      mnav.insertAdjacentHTML('beforeend', rowHtml(href, text));
    }
    if (isEn) {
      EN_NAV.forEach(function (n) { if (n && n.link) add(n.link, n.text); });
      return;
    }
    var links = document.querySelectorAll('.VPNavBarMenu a[href]');
    var count = 0;
    for (var i = 0; i < links.length; i++) {
      var a = links[i], h = a.getAttribute('href'), t = (a.textContent || '').trim();
      if (!h || h === '#' || !t) continue;
      h = mapNavLink(h, t);
      add(h, t);
      count++;
    }
    if (!count) {
      add('/guide?k=guide', '使用手册');
      add('/guide?k=advanced', '进阶教程');
      add('/download', '下载');
      add('/terms', '用户协议');
      add('/privacy', '隐私政策');
    }
  }

  /* 同步抽屉里「深色模式」行的开关/图标/文字状态 */
  function syncThemeRow(btn) {
    if (!btn) btn = document.querySelector('.v-mobile-theme');
    if (!btn) return;
    var dark = document.documentElement.classList.contains('dark');
    btn.setAttribute('aria-pressed', dark ? 'true' : 'false');
    var ic = btn.querySelector('.v-m-ic');
    if (ic) ic.innerHTML = dark ? MIC.sun : MIC.moon;
    var main = btn.querySelector('.v-m-main');
    if (main) main.textContent = isEn ? 'Dark mode' : '深色模式';
  }

  /* 底部两行：深色模式开关 + 语言切换（整行可点，语言仍走 goTarget 中英同路径映射）
     手机端 VitePress 自带的 VPNavScreen 被我们拦掉了，所以把外观开关收进抽屉，避免手机上没有切暗色的入口 */
  function addLangSwitch() {
    var menu = document.querySelector('.v-mobile-menu');
    if (!menu) return;
    var foot = menu.querySelector('.v-mobile-foot');
    if (!foot) {
      var panel = menu.querySelector('.v-mobile-panel');
      if (!panel) return;
      foot = document.createElement('div');
      foot.className = 'v-mobile-foot';
      panel.appendChild(foot);
    }
    if (!foot.querySelector('.v-mobile-theme')) {
      var btn = document.createElement('button');
      btn.type = 'button';
      btn.className = 'v-mobile-theme';
      btn.setAttribute('aria-label', isEn ? 'Toggle dark mode' : '切换深色模式');
      btn.innerHTML = '<span class="v-m-ic" aria-hidden="true">' + MIC.moon + '</span>'
        + '<span class="v-m-tx"><span class="v-m-main">' + (isEn ? 'Dark mode' : '深色模式') + '</span>'
        + '<span class="v-m-sub">' + (isEn ? '浅色 / 深色外观' : 'Light / dark appearance') + '</span></span>'
        + '<span class="v-m-switch" aria-hidden="true"><i></i></span>';
      btn.addEventListener('click', function (e) {
        e.preventDefault();
        var dark = !document.documentElement.classList.contains('dark');
        // 自己切 html.dark 并写入 VitePress 同款存储键（vitepress-theme-appearance），刷新后由 check-dark-mode 还原
        document.documentElement.classList.toggle('dark', dark);
        try { localStorage.setItem('vitepress-theme-appearance', dark ? 'dark' : 'light'); } catch (err) {}
        // 再让 VitePress 自己的开关跟上（aria-checked 还停留在旧状态时才点它），保证它的内部状态/图标一致
        var real = document.querySelector('.VPNavBarAppearance .VPSwitchAppearance');
        if (real && ((real.getAttribute('aria-checked') === 'true') !== dark)) {
          try { real.click(); } catch (err) {}
        }
        syncThemeRow(btn);
        setTimeout(function () { syncThemeRow(btn); }, 80);
      });
      foot.appendChild(btn);
      syncThemeRow(btn);
      menu.__aivSyncTheme = function () { syncThemeRow(btn); };
    }
    if (foot.querySelector('.v-mobile-lang')) return;
    var a = document.createElement('a');
    a.href = '#';
    a.className = 'v-mobile-lang';
    a.setAttribute('role', 'button');
    a.setAttribute('aria-label', isEn ? 'Switch to Simplified Chinese' : 'Switch to English');
    a.innerHTML = '<span class="v-m-ic" aria-hidden="true">' + MIC.globe + '</span>'
      + '<span class="v-m-tx"><span class="v-m-main">' + (isEn ? '简体中文' : 'English') + '</span>'
      + '<span class="v-m-sub">' + (isEn ? '切换到简体中文' : 'Switch language · 切换语言') + '</span></span>'
      + '<span class="v-m-chev" aria-hidden="true">' + MIC.chev + '</span>';
    a.addEventListener('click', function (e) { e.preventDefault(); goTarget(TARGET); });
    foot.appendChild(a);
  }

  /* 侧边栏外链箭头修复（抽屉样式已全部移入 custom-app.css，这里只留这两条） */
  function injectMenuCss() {
    if (document.getElementById('aiv-menu-fix')) return;
    var style = document.createElement('style');
    style.id = 'aiv-menu-fix';
    style.textContent = [
      '.VPSidebar .VPLink .text{white-space:nowrap;overflow:hidden;text-overflow:ellipsis;}',
      '.VPSidebar a.vp-external-link-icon::after{position:static;display:inline-block;margin-left:3px;vertical-align:middle;white-space:nowrap;}'
    ].join('\n');
    document.head.appendChild(style);
  }

  /* 建立抽屉外壳（只建一次）。打开由 wireHamburger 在捕获阶段负责，关闭走遮罩 / × / Esc / 点击导航项 */
  function ensureMenu() {
    var menu = document.querySelector('.v-mobile-menu');
    if (menu) return menu;
    menu = document.createElement('div');
    menu.className = 'v-mobile-menu';
    menu.setAttribute('role', 'dialog');
    menu.setAttribute('aria-modal', 'true');
    menu.setAttribute('aria-label', isEn ? 'Navigation menu' : '导航菜单');
    menu.innerHTML = '<div class="v-mobile-mask"></div>'
      + '<div class="v-mobile-panel">'
      + '<div class="v-mobile-head"><div class="v-mobile-brand"><span class="v-mobile-logo" aria-hidden="true"></span>'
      + '<span class="v-mobile-brandtxt"><b>AiVerse</b><small>' + (isEn ? 'NAVIGATION' : '导航菜单') + '</small></span></div>'
      + '<button class="v-mobile-close" type="button" aria-label="' + (isEn ? 'Close menu' : '关闭菜单') + '">' + MIC.close + '</button></div>'
      + '<nav class="v-mobile-nav" aria-label="' + (isEn ? 'Site' : '站点') + '"></nav>'
      + '<div class="v-mobile-foot"></div></div>';
    document.body.appendChild(menu);
    fillMobileNav(menu);
    addLangSwitch();

    function closeMenu() {
      if (!menu.classList.contains('open')) return;
      menu.classList.remove('open');
      var h = document.querySelector('.VPNavBarHamburger');
      if (h) { h.setAttribute('aria-expanded', 'false'); h.classList.remove('active'); }
      if (h && menu.contains(document.activeElement)) { try { h.focus({ preventScroll: true }); } catch (err) { h.focus(); } }
    }
    menu.__aivClose = closeMenu;
    menu.addEventListener('click', function (e) {
      var t = e.target;
      if (!t || !t.closest) return;
      if (t.closest('.v-mobile-mask') || t.closest('.v-mobile-close')) { e.preventDefault(); closeMenu(); return; }
      if (t.closest('a.v-m-route')) closeMenu();
    });
    document.addEventListener('keydown', function (e) {
      if ((e.key === 'Escape' || e.key === 'Esc') && menu.classList.contains('open')) { e.preventDefault(); closeMenu(); }
    });
    return menu;
  }

  /* SPA 路由切换（pushState / 返回）后刷新抽屉里的激活态，并保证抽屉是关闭的 */
  function hookRoute() {
    if (hookRoute.done) return;
    hookRoute.done = true;
    function refresh() {
      var menu = document.querySelector('.v-mobile-menu');
      if (!menu) return;
      if (menu.classList.contains('open') && menu.__aivClose) menu.__aivClose();
      fixTopNavLinks();
      fillMobileNav(menu);
    }
    var push = history.pushState;
    history.pushState = function () { var r = push.apply(this, arguments); setTimeout(refresh, 80); return r; };
    window.addEventListener('popstate', function () { setTimeout(refresh, 80); });
  }

  /* hydrate 后重建英文侧边栏/导航 DOM（改 __VP_SITE_DATA__ 对已接管 DOM 无效，故直接重建） */
  function rebuildEn() { rebuildEnSidebar(); rebuildEnNavMenu(); }
  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', rebuildEn);
  } else {
    rebuildEn();
  }

  /* 全量执行 */
  function run() {
    injectMenuCss();
    fixTopNavLinks();
    ensureMenu();
    addLangSwitch();
    hookRoute();
    // VitePress hydrate 后会回填导航 href，加载后再同步一次新官网路由
    window.addEventListener('load', function () {
      fixTopNavLinks();
      setTimeout(fixTopNavLinks, 350);
    });
    setTimeout(fixTopNavLinks, 400);
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', run);
  } else {
    run();
  }

  /* 下载页：切换版本通道/下载源时内容淡入过渡 */
  function addSwitchFade() {
    document.querySelectorAll('.switch').forEach(function (s) {
      s.addEventListener('click', function (e) {
        if (!e.target.closest('.switch-btn')) return;
        ['.info-card', '.pkgs', '.ver-big', '.release-note'].forEach(function (sel) {
          var el = document.querySelector(sel);
          if (!el) return;
          el.classList.remove('aiv-fade');
          void el.offsetWidth;
          el.classList.add('aiv-fade');
        });
      });
    });
  }
  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', addSwitchFade);
  } else {
    addSwitchFade();
  }
})();


/* 搜索按钮统一交给无后缀搜索页（避免 CDN 缓存查询结果） */
(function () {
  function wirePhpSearch() {
    document.addEventListener('click', function (e) {
      var btn = e.target && e.target.closest ? e.target.closest('.VPNavBarSearch button, .DocSearch-Button') : null;
      if (!btn) return;
      e.preventDefault();
      e.stopPropagation();
      location.href = /^\/en(\/|$)/.test(location.pathname) ? '/en/search/' : '/search/';
    }, true);
  }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', wirePhpSearch);
  else wirePhpSearch();
})();


/* 汉堡事件委托：英文页导航重建后监听仍生效，点击右上角展开居中菜单 */
(function () {
  function wireHamburger() {
    document.addEventListener('click', function (e) {
      var ham = e.target && e.target.closest ? e.target.closest('.VPNavBarHamburger') : null;
      if (!ham) return;
      var menu = document.querySelector('.v-mobile-menu');
      if (!menu) return;
      // 捕获阶段拦下：不让 VitePress 自己的 VPNavScreen 一起弹出来（两套遮罩叠一起）
      e.preventDefault();
      e.stopPropagation();
      if (menu.classList.contains('open')) {
        if (menu.__aivClose) menu.__aivClose(); else menu.classList.remove('open');
        return;
      }
      menu.classList.add('open');
      ham.setAttribute('aria-expanded', 'true');
      if (menu.__aivSyncTheme) menu.__aivSyncTheme();
      var c = menu.querySelector('.v-mobile-close');
      if (c) setTimeout(function () { try { c.focus({ preventScroll: true }); } catch (err) { c.focus(); } }, 30);
    }, true);
  }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', wireHamburger);
  else wireHamburger();
})();

/* ---- 6. 宽表格包裹层：只让表格自己横向滚动，不把整页撑宽 ----
 * 原生 display:table 的宽表格会把文档 scrollWidth 撑大，手机上整页可右滑。
 * 给每张文档表格套一层 overflow-x:auto 的容器，滚动只发生在表格内部。 */
(function () {
  function wrapTables() {
    var tables = document.querySelectorAll('.vp-doc table');
    for (var i = 0; i < tables.length; i++) {
      var t = tables[i];
      if (t.parentElement && t.parentElement.classList.contains('vp-table-wrap')) continue;
      var w = document.createElement('div');
      w.className = 'vp-table-wrap';
      t.parentNode.insertBefore(w, t);
      w.appendChild(t);
    }
  }
  wrapTables();
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', wrapTables);
  else wrapTables();
  window.addEventListener('load', wrapTables);
  function startObserve() {
    try {
      var mo = new MutationObserver(function () { wrapTables(); });
      mo.observe(document.body, { childList: true, subtree: true });
    } catch (e) {}
  }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', startObserve);
  else startObserve();
})();

/* ---- 第 7 节：非文档路由（/download、/status、/releases 等）绕过 VitePress 客户端路由 ----
   这些路径是独立的静态页 / PHP 路由，不在 VitePress 的文档路由表里；
   客户端路由拦截点击后找不到对应文档，会直接渲染 404 组件（但服务器其实是 200）。
   这里在捕获阶段拦下，改用整页跳转，保证和直接输入地址的行为一致。 */
(function () {
  var STATIC_PATHS = ['/', '/en', '/about', '/en/about', '/guide', '/en/guide', '/download', '/en/download'];
  function onClick(e) {
    if (e.defaultPrevented || e.button !== 0) return;
    if (e.metaKey || e.ctrlKey || e.shiftKey || e.altKey) return;
    var a = e.target && e.target.closest ? e.target.closest('a') : null;
    if (!a) return;
    if (a.target === '_blank' || a.hasAttribute('download')) return;
    var u;
    try { u = new URL(a.href, location.href); } catch (err) { return; }
    if (u.origin !== location.origin) return;
    var p = u.pathname.replace(/index\.html$/i, '').replace(/\.html$/i, '').replace(/\/+$/, '') || '/';
    // 旧顶部导航里的「使用手册/进阶教程」也按新官网引导页走整页跳转
    var inTopNav = !!(a.closest && a.closest('.VPNavBarMenu'));
    if (inTopNav) {
      var tx = (a.textContent || '').trim();
      if (/^(使用手册|Guide)$/i.test(tx)) { u = new URL((/^\/en(\/|$)/.test(location.pathname) ? '/en' : '') + '/guide?k=guide', location.origin); p = '/guide'; }
      else if (/^(进阶教程|Advanced)$/i.test(tx)) { u = new URL((/^\/en(\/|$)/.test(location.pathname) ? '/en' : '') + '/guide?k=advanced', location.origin); p = '/guide'; }
    }
    var full = STATIC_PATHS.indexOf(p) >= 0 || /^\/(releases|status|get|meta|api|assets)(\/|$)/.test(u.pathname);
    if (!full) return;
    e.preventDefault();
    e.stopPropagation();
    window.location.assign(u.href);
  }
  // 用 window 捕获阶段，抢在 VitePress 自己的 document 监听之前
  window.addEventListener('click', onClick, true);
})();
