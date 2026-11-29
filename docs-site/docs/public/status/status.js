(function () {
  var $ = function (id) { return document.getElementById(id); };
  var API = '/api/status';
  var LANG = (document.documentElement.lang || 'zh-CN').toLowerCase().indexOf('en') === 0 ? 'en' : 'zh';

  var T = {
    zh: {
      up: '一切正常', down: '部分服务不可用', degraded: '部分服务降级', unknown: '正在采集数据',
      subUp: '所有受监控的组件目前都在正常提供服务。',
      subDown: '有组件探测失败，详情见下方事件记录。',
      subDeg: '有组件响应异常，正在观察。',
      subUnknown: '监控数据尚未采集完成，稍后自动刷新。',
      dataTime: '数据时间 ', live: '实时数据', collecting: '数据采集中',
      noEvents: '目前没有进行中的事件',
      noEventsDesc: '这里只展示进行中的事件，以及恢复后 30 分钟内的事件。更早的记录在下方历史里。若你遇到问题但此处没有记录，通常是本地网络或线路问题。',
      startedAt: '开始于 ', affected: '影响 ',
      known: '已知 ', cells: ' 格', avail: ' · 可用 ',
      noMonitor: '暂无监控组件', noMonitorDesc: '探测任务尚未写入数据。',
      noHistory: '最近 15 天没有记录', noHistoryDesc: '探测一直在正常完成，没有产生中断事件。',
      resolved: '已恢复', ongoing: '进行中', impact: '影响 · ', detail: '详情 →',
      st: { UP: '正常', DEGRADED: '降级', DOWN: '中断', MAINTENANCE: '维护中', UNKNOWN: '暂无数据' },
      noDataCell: '无数据', titleUp: 'AiVerse · 一切正常', titleDown: 'AiVerse · 部分服务不可用', title: 'AiVerse · 服务状态',
      loadFail: '数据读取失败', loadFailDesc: '状态接口暂时不可用：'
    },
    en: {
      up: 'All systems operational', down: 'Partial service outage', degraded: 'Partial service degradation', unknown: 'Collecting data',
      subUp: 'All monitored components are serving normally.',
      subDown: 'A component failed its probe — see the incidents below.',
      subDeg: 'A component responded abnormally; still observing.',
      subUnknown: 'Monitoring data is still being collected; this page refreshes automatically.',
      dataTime: 'Data time ', live: 'Live', collecting: 'Collecting',
      noEvents: 'No ongoing incidents',
      noEventsDesc: 'Only ongoing incidents and those resolved within the last 30 minutes are shown here. Older records are in the history below. If you see a problem that is not listed here, it is usually your local network or route.',
      startedAt: 'Started ', affected: 'Affecting ',
      known: 'Known ', cells: ' cells', avail: ' · Uptime ',
      noMonitor: 'No components', noMonitorDesc: 'The prober has not written any data yet.',
      noHistory: 'No records in the last 15 days', noHistoryDesc: 'Probes have been completing normally, with no outages.',
      resolved: 'Resolved', ongoing: 'Ongoing', impact: 'Affecting · ', detail: 'Details →',
      st: { UP: 'Up', DEGRADED: 'Degraded', DOWN: 'Down', MAINTENANCE: 'Maintenance', UNKNOWN: 'No data' },
      noDataCell: 'no data', titleUp: 'AiVerse · All systems operational', titleDown: 'AiVerse · Partial service outage', title: 'AiVerse · Service Status',
      loadFail: 'Failed to load data', loadFailDesc: 'Status API unavailable: '
    }
  }[LANG];

  function pad(n) { return n < 10 ? '0' + n : '' + n; }
  var FMT = null;
  try { FMT = new Intl.DateTimeFormat(LANG === 'en' ? 'en-GB' : 'zh-CN', { timeZone: 'Asia/Shanghai', month: 'numeric', day: 'numeric', hour: '2-digit', minute: '2-digit', hour12: false }); } catch (e) { FMT = null; }
  function tzTime(ts) {
    var d = new Date(ts * 1000);
    if (!FMT) return (d.getMonth() + 1) + '/' + d.getDate() + ' ' + pad(d.getHours()) + ':' + pad(d.getMinutes());
    var p = {};
    FMT.formatToParts(d).forEach(function (x) { p[x.type] = x.value; });
    return p.month + '/' + p.day + ' ' + p.hour + ':' + p.minute;
  }
  function dur(sec) {
    if (LANG === 'en') {
      if (sec < 60) return sec + 's';
      if (sec < 3600) return Math.round(sec / 60) + ' min';
      if (sec < 86400) return (sec / 3600).toFixed(sec % 3600 ? 1 : 0) + ' h';
      return (sec / 86400).toFixed(1) + ' d';
    }
    if (sec < 60) return sec + ' 秒';
    if (sec < 3600) return Math.round(sec / 60) + ' 分钟';
    if (sec < 86400) return (sec / 3600).toFixed(sec % 3600 ? 1 : 0) + ' 小时';
    return (sec / 86400).toFixed(1) + ' 天';
  }
  function pct(v) { return v == null ? '—' : v.toFixed(1) + '%'; }

  function overall(list) {
    if (!list.length) return 'UNKNOWN';
    var down = false, deg = false;
    list.forEach(function (m) { if (m.status === 'DOWN') down = true; else if (m.status !== 'UP') deg = true; });
    return down ? 'DOWN' : deg ? 'DEGRADED' : 'UP';
  }

  function hero(data) {
    var st = overall(data.monitors || []);
    var map = { UP: [T.up, T.subUp], DOWN: [T.down, T.subDown], DEGRADED: [T.degraded, T.subDeg], UNKNOWN: [T.unknown, T.subUnknown] };
    $('heroTitle').textContent = map[st][0];
    $('heroSub').textContent = map[st][1];
    $('kicker').className = 'kicker' + (st === 'DOWN' ? ' down' : st === 'DEGRADED' ? ' warn' : '');
    $('chipTime').textContent = T.dataTime + tzTime(data.generated_at) + ' (UTC+8)';
    $('chipState').textContent = data.data_state === 'live' ? T.live : T.collecting;
    document.title = st === 'UP' ? T.titleUp : st === 'DOWN' ? T.titleDown : T.title;
  }

  function monitors(data) {
    var box = $('monitors');
    box.innerHTML = '';
    (data.monitors || []).forEach(function (m) {
      var el = document.createElement('div');
      el.className = 'mon';
      var bars = (m.history || []).map(function (h) {
        var cls = !h.known ? '' : h.status === 'UP' ? ' up' : h.status === 'DOWN' ? ' down' : h.status === 'DEGRADED' ? ' deg' : '';
        var tip = tzTime(h.start_ts) + ' → ' + tzTime(h.end_ts) + ' · ' + (h.known ? (T.st[h.status] || h.status) : T.noDataCell);
        return '<span class="bar' + cls + '" title="' + tip + '"></span>';
      }).join('');
      var dot = m.status === 'DOWN' ? ' down' : m.status === 'DEGRADED' ? ' deg' : '';
      el.innerHTML =
        '<div class="mon-top"><div class="mon-name"><span class="mon-dot' + dot + '"></span>' + (LANG === 'en' && m.name_en ? m.name_en : m.name) + '</div>' +
        '<div class="mon-meta">' + T.known + (m.known_cells || 0) + ' / ' + (m.total_cells || 30) + T.cells + T.avail + pct(m.uptime) +
        ' <span class="tag' + (m.status === 'DOWN' ? ' down' : '') + '">' + (T.st[m.status] || m.status) + '</span></div></div>' +
        '<div class="bars">' + bars + '</div>' +
        '<div class="bar-axis"><span>' + (LANG === 'en' ? '30 days ago' : '30 天前') + '</span><span>' + (LANG === 'en' ? 'now' : '现在') + '</span></div>';
      box.appendChild(el);
    });
    if (!(data.monitors || []).length) {
      box.innerHTML = '<div class="card"><h3>' + T.noMonitor + '</h3><p class="muted">' + T.noMonitorDesc + '</p></div>';
    }
  }

  function events(data) {
    var el = $('eventsCard');
    var live = (data.incidents || []).filter(function (i) { return i.state !== 'RESOLVED'; });
    if (!live.length) {
      el.innerHTML = '<h3>' + T.noEvents + '</h3><p class="muted">' + T.noEventsDesc + '</p>';
      return;
    }
    el.innerHTML = live.slice(0, 3).map(function (i) {
      var aff = (i.affected || []).map(function (a) { return a.name || a.monitor_id; }).join(LANG === 'en' ? ', ' : '、');
      return '<h3>' + (LANG === 'en' && i.title_en ? i.title_en : i.title) + '</h3><p class="muted">' + T.startedAt + tzTime(i.started_at) + ' · ' + T.affected + aff + '</p>';
    }).join('<hr style="border:0;border-top:1px solid var(--border);margin:12px 0">');
  }

  function history(data) {
    var box = $('history');
    var list = (data.incidents || []).slice(0, 20);
    if (!list.length) {
      box.innerHTML = '<div class="card"><h3>' + T.noHistory + '</h3><p class="muted">' + T.noHistoryDesc + '</p></div>';
      return;
    }
    box.innerHTML = list.map(function (i) {
      var sec = Math.max(1, (i.resolved_at || Math.floor(Date.now() / 1000)) - i.started_at);
      var aff = (i.affected || []).map(function (a) { return a.name || a.monitor_id; }).join(LANG === 'en' ? ', ' : '、');
      return '<div class="inc"><div class="inc-main">' +
        '<div class="inc-top"><span class="badge' + (i.state === 'RESOLVED' ? ' resolved' : '') + '">' + (i.state === 'RESOLVED' ? T.resolved : T.ongoing) + '</span>' +
        '<span>' + tzTime(i.started_at) + ' → ' + tzTime(i.resolved_at || Math.floor(Date.now() / 1000)) + ' · ' + dur(sec) + '</span></div>' +
        '<div class="inc-title">' + (LANG === 'en' && i.title_en ? i.title_en : i.title) + '</div>' +
        '<p class="inc-aff">' + T.impact + (aff || '—') + '</p></div>' +
        (i.detail_url ? '<a class="inc-more" href="' + i.detail_url + '">' + T.detail + '</a>' : '') +
        '</div>';
    }).join('');
  }

  $('year').textContent = new Date().getFullYear();
  fetch(API, { cache: 'no-store' })
    .then(function (r) { if (!r.ok) throw new Error('HTTP ' + r.status); return r.json(); })
    .then(function (data) { hero(data); monitors(data); events(data); history(data); })
    .catch(function (e) {
      $('heroTitle').textContent = T.loadFail;
      $('heroSub').textContent = T.loadFailDesc + e.message;
    });
})();
