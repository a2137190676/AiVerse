<script setup>
/**
 * AiVerse 首页 v3 ·「产品优先」的首页布局
 * - 文案仍来自 docs/index.md 与 docs/en/index.md 的 frontmatter（hero / features / actions）
 * - 只重排结构与按钮层级：主 CTA 是「下载 APK」（带最新正式版号），快速上手/社区链接降为次要入口
 * - 色板、圆角、阴影沿用下载页 v2 的暖纸 / 墨绿体系（样式在 docs/public/custom-app.css 的 aivh-* 段）
 * - 最新版本号在挂载后从 /releases 拉取并回填，失败则保持占位符，不影响首屏
 */
import { computed, onMounted, ref } from 'vue'
import { useData } from 'vitepress'

const { frontmatter, lang } = useData()
const isEn = computed(() => String(lang.value || '').toLowerCase().startsWith('en'))
const fm = computed(() => frontmatter.value || {})
const hero = computed(() => fm.value.hero || {})
const actions = computed(() =>
  (Array.isArray(hero.value.actions) ? hero.value.actions : []).filter((a) => a && a.link && a.text)
)
const primary = computed(
  () =>
    actions.value.find((a) => /download/i.test(String(a.link))) || {
      text: isEn.value ? 'Download APK' : '下载 APK',
      link: isEn.value ? '/en/download' : '/download'
    }
)
const secondary = computed(
  () =>
    actions.value.find((a) => /quick-start|guide/i.test(String(a.link))) || {
      text: isEn.value ? 'Quick Start' : '快速上手',
      link: isEn.value ? '/en/guide/quick-start' : '/guide/quick-start'
    }
)
const socials = computed(() => actions.value.filter((a) => a !== primary.value && a !== secondary.value))
const features = computed(() => (Array.isArray(fm.value.features) ? fm.value.features : []))
const guideLink = computed(() => secondary.value.link)

/* 最新版本号：先渲染占位符，挂载后再回填（SSR 与首帧一致，不会 hydration mismatch） */
const latest = ref({ stable: '', beta: '' })
onMounted(() => {
  if (typeof fetch !== 'function') return
  fetch('/releases', { headers: { Accept: 'application/json' } })
    .then((r) => (r && r.ok ? r.json() : null))
    .then((list) => {
      if (!Array.isArray(list)) return
      const next = { stable: '', beta: '' }
      for (const r of list) {
        if (!r || r.draft || !r.tag_name) continue
        if (r.prerelease) {
          if (!next.beta) next.beta = r.tag_name
        } else if (!next.stable) {
          next.stable = r.tag_name
        }
      }
      latest.value = next
    })
    .catch(() => {})
})

const COPY = {
  zh: {
    kicker: '开源项目 · GPL-3.0 · 面向 Android',
    chips: ['Android 8.0 及以上', '内置 Linux 容器与终端', '模型自备 API Key'],
    primarySub: (v) => (v ? `最新正式版 ${v} · 约 20 MB` : '最新正式版 · 约 20 MB'),
    sourceLabel: '源码与社区',
    cmd: 'aiverse status',
    termLines: [
      { b: 'Linux 容器', n: 'Alpine · PRoot · arm64 / x86_64' },
      { b: 'AI Agent', n: '读写文件 · 执行命令 · 运行构建' },
      { b: 'Git · MCP · 远程 SSH', n: '已就绪' }
    ],
    foot: ['最新正式版', '最新预览版'],
    featKicker: '核心能力',
    featTitle: '一个装进口袋的 AI 开发工作站',
    featDesc: '从写代码、跑终端到提交，常用的开发流程都装进这一部手机里。',
    startKicker: '三步开始使用',
    startTitle: '现在就把开发环境装进口袋',
    steps: [
      { t: '下载安装包', d: '按手机芯片选择 ARM64 或 Universal，安装包经 GitCode 镜像分发。' },
      { t: '允许安装未知应用', d: '首次从浏览器安装时，按系统提示授权「安装未知应用」后返回即可继续。' },
      { t: '初始化容器并填入 API Key', d: '首次进入终端会自动解压系统、安装基础工具；模型使用你自己的 API Key。' }
    ],
    startDownload: '下载 APK',
    startGuide: '阅读快速上手'
  },
  en: {
    kicker: 'Open source · GPL-3.0 · For Android',
    chips: ['Android 8.0 or later', 'Built-in Linux container & terminal', 'Bring your own API key'],
    primarySub: (v) => (v ? `Latest stable ${v} · about 20 MB` : 'Latest stable · about 20 MB'),
    sourceLabel: 'Source & community',
    cmd: 'aiverse status',
    termLines: [
      { b: 'Linux container', n: 'Alpine · PRoot' },
      { b: 'AI Agent', n: 'read/write · shell · builds' },
      { b: 'Git · MCP · Remote SSH', n: 'ready' }
    ],
    foot: ['Latest stable', 'Latest preview'],
    featKicker: 'Capabilities',
    featTitle: 'A full AI dev workstation in your pocket',
    featDesc: 'From writing code and running the terminal to committing — the everyday workflow fits in one phone.',
    startKicker: 'Get started in 3 steps',
    startTitle: 'Put a dev environment in your pocket today',
    steps: [
      { t: 'Download the APK', d: 'Pick ARM64 or Universal for your device; packages are served from the GitCode mirror.' },
      { t: 'Allow install & grant permissions', d: 'On first install from a browser, allow “Install unknown apps” as prompted.' },
      { t: 'Init the container & add your API key', d: 'The terminal sets up the system on first launch; models use your own API key.' }
    ],
    startDownload: 'Download APK',
    startGuide: 'Read Quick Start'
  }
}
const T = computed(() => (isEn.value ? COPY.en : COPY.zh))

/* 24 网格线性图标（与下载页同一套描边语言：1.8、圆角端点） */
const ICONS = {
  device:
    '<svg viewBox="0 0 24 24"><rect x="6.5" y="2.5" width="11" height="19" rx="2.6"/><path d="M10.5 18.5h3"/></svg>',
  terminal:
    '<svg viewBox="0 0 24 24"><rect x="3" y="4" width="18" height="16" rx="2.6"/><path d="m7 9 3 3-3 3"/><path d="M13 15h4"/></svg>',
  key:
    '<svg viewBox="0 0 24 24"><circle cx="7.5" cy="15.5" r="4.2"/><path d="M10.7 12.4 20 3"/><path d="m15.5 7.5 2.6 2.6"/><path d="m18.2 4.8 2 2"/></svg>',
  download:
    '<svg viewBox="0 0 24 24"><path d="M12 4v11"/><path d="m7.5 11 4.5 4.5 4.5-4.5"/><path d="M5 20h14"/></svg>',
  arrowRight:
    '<svg viewBox="0 0 24 24"><path d="M5 12h14"/><path d="m13 6 6 6-6 6"/></svg>',
  arrowUpRight:
    '<svg viewBox="0 0 24 24"><path d="M7 17 17 7"/><path d="M8 7h9v9"/></svg>',
  github:
    '<svg class="aivh-fill" viewBox="0 0 24 24"><path fill="currentColor" stroke="none" d="M12 .5C5.65.5.5 5.65.5 12a11.5 11.5 0 0 0 7.86 10.92c.58.1.79-.25.79-.56v-2.17c-3.2.7-3.88-1.36-3.88-1.36-.52-1.34-1.28-1.7-1.28-1.7-1.05-.71.08-.7.08-.7 1.16.08 1.77 1.19 1.77 1.19 1.03 1.77 2.7 1.26 3.36.96.1-.75.4-1.26.73-1.55-2.55-.29-5.24-1.28-5.24-5.7 0-1.26.45-2.29 1.19-3.1-.12-.29-.52-1.46.11-3.05 0 0 .97-.31 3.17 1.18a11 11 0 0 1 5.78 0c2.2-1.49 3.17-1.18 3.17-1.18.63 1.59.23 2.76.11 3.05.74.81 1.19 1.84 1.19 3.1 0 4.43-2.7 5.4-5.26 5.69.41.36.78 1.06.78 2.14v3.17c0 .31.21.67.8.56A11.5 11.5 0 0 0 23.5 12C23.5 5.65 18.35.5 12 .5z"/></svg>',
  check: '<svg viewBox="0 0 24 24"><path d="m5 12.5 4.5 4.5L19 7.5"/></svg>',
  agent:
    '<svg viewBox="0 0 24 24"><path d="M12 3.5 13.7 8.3 18.5 10 13.7 11.7 12 16.5 10.3 11.7 5.5 10 10.3 8.3z"/><path d="m18.5 15.5.8 2.2 2.2.8-2.2.8-.8 2.2-.8-2.2-2.2-.8 2.2-.8z"/></svg>',
  globe:
    '<svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="9"/><path d="M3 12h18"/><ellipse cx="12" cy="12" rx="4" ry="9"/></svg>',
  history:
    '<svg viewBox="0 0 24 24"><path d="M3 12a9 9 0 1 0 2.8-6.5L3 8"/><path d="M3 3.5V8h4.5"/><path d="M12 7.5V12l3 2"/></svg>',
  layers:
    '<svg viewBox="0 0 24 24"><path d="m12 3.5 8.5 4.5-8.5 4.5L3.5 8z"/><path d="m3.5 12.5 8.5 4.5 8.5-4.5"/><path d="m3.5 16.5 8.5 4.5 8.5-4.5"/></svg>',
  branch:
    '<svg viewBox="0 0 24 24"><circle cx="6" cy="5" r="2.2"/><circle cx="6" cy="19" r="2.2"/><circle cx="18" cy="7" r="2.2"/><path d="M6 7.2v9.6"/><path d="M18 9.2c0 4.3-4.2 5-9.6 5.4"/></svg>',
  package:
    '<svg viewBox="0 0 24 24"><path d="m12 3 8 4.5v9L12 21l-8-4.5v-9z"/><path d="m4 7.5 8 4.5 8-4.5"/><path d="M12 12v9"/></svg>'
}
/* 7 个能力点按顺序配图标；以后 frontmatter 增删条目时按模取，不会缺图标 */
const FEAT_ICONS = ['agent', 'terminal', 'globe', 'history', 'layers', 'branch', 'package']
</script>

<template>
  <div class="aivh">
    <!-- 首屏：左文案 + 主 CTA，右「运行状态」终端卡 -->
    <section class="aivh-hero">
      <div class="aivh-wrap aivh-hero-grid">
        <div class="aivh-hero-main">
          <p class="aivh-kicker"><span class="aivh-dot" aria-hidden="true"></span><span>AiVerse · {{ T.kicker }}</span></p>
          <h1 class="aivh-headline">{{ hero.text }}</h1>
          <p class="aivh-lede">{{ hero.tagline }}</p>
          <ul class="aivh-specs">
            <li><span class="aivh-ic" v-html="ICONS.device"></span>{{ T.chips[0] }}</li>
            <li><span class="aivh-ic" v-html="ICONS.terminal"></span>{{ T.chips[1] }}</li>
            <li><span class="aivh-ic" v-html="ICONS.key"></span>{{ T.chips[2] }}</li>
          </ul>
          <div class="aivh-cta-row">
            <a class="aivh-btn aivh-btn-primary" :href="primary.link">
              <span class="aivh-btn-ic" v-html="ICONS.download"></span>
              <span class="aivh-btn-tx"><b>{{ primary.text }}</b><small>{{ T.primarySub(latest.stable) }}</small></span>
            </a>
            <a class="aivh-btn aivh-btn-secondary" :href="secondary.link">
              <span>{{ secondary.text }}</span><span class="aivh-ic" v-html="ICONS.arrowRight"></span>
            </a>
          </div>
          <div v-if="socials.length" class="aivh-links">
            <span class="aivh-links-label">{{ T.sourceLabel }}</span>
            <a v-for="s in socials" :key="s.link" :href="s.link" target="_blank" rel="noreferrer">
              <span class="aivh-ic" v-html="/github/i.test(String(s.link)) ? ICONS.github : ICONS.arrowUpRight"></span>{{ s.text }}
            </a>
          </div>
        </div>

        <aside class="aivh-hero-side" aria-hidden="true">
          <div class="aivh-term">
            <div class="aivh-term-bar">
              <span class="aivh-term-logo"></span>
              <span class="aivh-term-title">aiverse · mobile workstation</span>
              <span class="aivh-term-dots"><i></i><i></i><i></i></span>
            </div>
            <div class="aivh-term-body">
              <p><span class="p1">$</span><span>{{ T.cmd }}</span></p>
              <p v-for="ln in T.termLines" :key="ln.b" class="aivh-tl">
                <span class="aivh-ok" v-html="ICONS.check"></span><b>{{ ln.b }}</b><span class="aivh-note">{{ ln.n }}</span>
              </p>
              <p><span class="p1">$</span><span class="aivh-caret"></span></p>
            </div>
            <div class="aivh-term-foot">
              <div><small>{{ T.foot[0] }}</small><b>{{ latest.stable || '—' }}</b></div>
              <div><small>{{ T.foot[1] }}</small><b>{{ latest.beta || '—' }}</b></div>
            </div>
          </div>
        </aside>
      </div>
    </section>

    <!-- 核心能力：12 列便当格（1/2 行首卡加宽，6/7 收尾成对） -->
    <section v-if="features.length" class="aivh-sec aivh-feats">
      <div class="aivh-wrap">
        <header class="aivh-sec-head">
          <p class="aivh-sec-kicker">{{ T.featKicker }}</p>
          <h2>{{ T.featTitle }}</h2>
          <p>{{ T.featDesc }}</p>
        </header>
        <div class="aivh-bento">
          <article v-for="(f, i) in features" :key="i" class="aivh-feat">
            <div class="aivh-feat-top">
              <span class="aivh-feat-ic" v-html="ICONS[FEAT_ICONS[i % FEAT_ICONS.length]]"></span>
              <span class="aivh-feat-no">{{ String(i + 1).padStart(2, '0') }}</span>
            </div>
            <h3>{{ f.title }}</h3>
            <p>{{ f.details }}</p>
          </article>
        </div>
      </div>
    </section>

    <!-- 收尾：三步开始使用 -->
    <section class="aivh-sec aivh-start">
      <div class="aivh-wrap">
        <div class="aivh-start-panel">
          <div class="aivh-start-head">
            <p class="aivh-start-kicker">{{ T.startKicker }}</p>
            <h2>{{ T.startTitle }}</h2>
          </div>
          <ol class="aivh-steps">
            <li v-for="(s, i) in T.steps" :key="i">
              <b>{{ i + 1 }}</b>
              <div><strong>{{ s.t }}</strong><span>{{ s.d }}</span></div>
            </li>
          </ol>
          <div class="aivh-start-actions">
            <a class="aivh-btn aivh-btn-light" :href="primary.link">
              <span class="aivh-ic" v-html="ICONS.download"></span><span>{{ T.startDownload }}</span>
            </a>
            <a class="aivh-btn aivh-btn-ghost" :href="guideLink">
              <span>{{ T.startGuide }}</span><span class="aivh-ic" v-html="ICONS.arrowRight"></span>
            </a>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>