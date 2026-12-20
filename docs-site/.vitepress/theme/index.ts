import DefaultTheme from 'vitepress/theme'
import MarkdownActions from './components/MarkdownActions.vue'
import TranslationBanner from './components/TranslationBanner.vue'
import BilibiliEmbed from './components/BilibiliEmbed.vue'
import HomeV3 from './components/HomeV3.vue'
import { installSidebarMemory, restoreAfterRouteChange } from './sidebar-memory'
import { h } from 'vue'
import type { App } from 'vue'

type Router = { onAfterRouteChanged?: (to: string) => void }

export default {
  extends: DefaultTheme,
  Layout() {
    return h(DefaultTheme.Layout, null, {
      // 首页 v3：挂在 home-hero-before 槽位（VPHome 的第一个子节点），
      // 默认的 VPHero / VPFeatures 由 custom-app.css 中的 :has(.aivh) 规则隐藏；
      // 首页正文（重要说明等 Markdown）继续由 VitePress 渲染并保留。
      'home-hero-before': () => [h(TranslationBanner), h(HomeV3)],
      'aside-outline-before': () => h(MarkdownActions, { mode: 'aside' }),
      'doc-before': () => [h(TranslationBanner), h(MarkdownActions, { mode: 'doc' })]
    })
  },
  enhanceApp({ app, router }: { app: App; router?: Router }) {
    app.component('BilibiliEmbed', BilibiliEmbed)

    // 只在浏览器端跑：记住侧边栏分组的展开/收起状态，路由切换后回填
    if (typeof window !== 'undefined' && router) {
      installSidebarMemory()
      const previous = router.onAfterRouteChanged
      router.onAfterRouteChanged = (to: string) => {
        previous?.(to)
        restoreAfterRouteChange()
      }
    }
  }
}