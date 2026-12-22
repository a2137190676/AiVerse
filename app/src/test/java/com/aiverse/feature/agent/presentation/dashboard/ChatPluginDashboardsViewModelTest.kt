package com.aiverse.feature.agent.presentation.dashboard

import com.aiverse.feature.agent.data.local.dao.CallSummary
import com.aiverse.feature.agent.data.local.dao.LlmCallRecordDao
import com.aiverse.feature.agent.domain.dashboard.DashboardDefinition
import com.aiverse.feature.agent.domain.dashboard.DashboardRefreshBus
import com.aiverse.feature.agent.domain.dashboard.DashboardRefreshReason
import com.aiverse.feature.agent.domain.dashboard.DashboardSource
import com.aiverse.feature.settings.domain.model.AdaptiveCardRoot
import com.aiverse.feature.settings.domain.model.DashboardContext
import com.aiverse.feature.settings.domain.model.ProviderDashboardResult
import com.aiverse.feature.settings.domain.model.ProviderDashboardState
import com.aiverse.feature.settings.domain.model.TextBlockElement
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChatPluginDashboardsViewModelTest {

    private val mainDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(mainDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeSource(definitions: List<DashboardDefinition>) : DashboardSource {
        override val definitions = MutableStateFlow(definitions)
        val renderCalls = mutableListOf<Pair<String, DashboardContext>>()
        val actionCalls = mutableListOf<Triple<String, String, Map<String, Any>>>()
        var renderImpl: suspend (DashboardDefinition) -> ProviderDashboardResult? = { result("render:${it.localId}") }
        var actionImpl: suspend (DashboardDefinition) -> ProviderDashboardResult? = { result("action:${it.localId}") }

        override suspend fun render(definition: DashboardDefinition, context: DashboardContext) =
            renderCalls.add(definition.key to context).let { renderImpl(definition) }

        override suspend fun action(
            definition: DashboardDefinition,
            actionId: String,
            formValues: Map<String, Any>,
            context: DashboardContext
        ) = actionCalls.add(Triple(definition.key, actionId, formValues)).let { actionImpl(definition) }
    }

    private fun def(localId: String, vararg reasons: DashboardRefreshReason) = DashboardDefinition(
        pluginId = "p",
        localId = localId,
        refreshOn = reasons.toSet()
    )

    companion object {
        private fun result(text: String) =
            ProviderDashboardResult(card = AdaptiveCardRoot(body = listOf(TextBlockElement(text))))

        private fun emptySummary() = CallSummary(
            calls = 0,
            inputTokens = 0,
            outputTokens = 0,
            cachedInputTokens = 0,
            cacheCreationTokens = 0,
            errors = 0,
            avgTtfbMillis = null,
            avgDurationMillis = null
        )

        private fun callRecords(summary: CallSummary? = null): LlmCallRecordDao {
            val records = mockk<LlmCallRecordDao>(relaxed = true)
            every { records.getSessionSummary(any()) } returns MutableStateFlow(summary ?: emptySummary())
            return records
        }

        private fun vm(source: FakeSource, records: LlmCallRecordDao = callRecords()) =
            ChatPluginDashboardsViewModel(source, records, DashboardRefreshBus())

        private fun rendered(calls: List<Pair<String, DashboardContext>>) = calls.map { it.first to it.second.refreshReason }
    }

    @Test
    fun refresh_filtersByRefreshOn() = runTest(mainDispatcher) {
            val source = FakeSource(listOf(def("a", DashboardRefreshReason.SESSION), def("b", DashboardRefreshReason.LLM)))
            val vm = vm(source)
            backgroundScope.launch { vm.items.collect { } }
            runCurrent()

            vm.refresh(DashboardRefreshReason.SESSION)
            runCurrent()

            assertEquals(listOf("p:a" to "session"), rendered(source.renderCalls))
            val items = vm.items.value
            assertEquals(listOf("p:a"), items.map { it.definition.key })
            assertTrue(items.single().state is ProviderDashboardState.Success)
    }

    @Test
    fun refresh_onlyTargetsRequestedKey() = runTest(mainDispatcher) {
            val source = FakeSource(
                listOf(
                    def("a", DashboardRefreshReason.MANUAL),
                    def("b", DashboardRefreshReason.MANUAL)
                )
            )
            val vm = vm(source)
            backgroundScope.launch { vm.items.collect { } }
            runCurrent()

            vm.refresh(DashboardRefreshReason.MANUAL, only = "p:b")
            runCurrent()

            assertEquals(listOf("p:b" to "manual"), rendered(source.renderCalls))
    }

    @Test
    fun refresh_skipsWhileLoading() = runTest(mainDispatcher) {
            val source = FakeSource(listOf(def("a", DashboardRefreshReason.SESSION)))
            val vm = vm(source)
            backgroundScope.launch { vm.items.collect { } }
            runCurrent()
            vm.refresh(DashboardRefreshReason.SESSION)
            runCurrent()

            val gate = CompletableDeferred<ProviderDashboardResult>()
            source.renderImpl = { gate.await() }
            vm.refresh(DashboardRefreshReason.SESSION)
            runCurrent()
            assertTrue(vm.items.value.single().state is ProviderDashboardState.Loading)
            vm.refresh(DashboardRefreshReason.SESSION)
            runCurrent()
            assertEquals(2, source.renderCalls.size)

            gate.complete(result("done"))
            runCurrent()
            assertTrue(vm.items.value.single().state is ProviderDashboardState.Success)
    }

    @Test
    fun submit_marksBusyAndReplacesCard() = runTest(mainDispatcher) {
            val source = FakeSource(listOf(def("a", DashboardRefreshReason.SESSION)))
            val gate = CompletableDeferred<ProviderDashboardResult>()
            source.actionImpl = { gate.await() }
            val vm = vm(source)
            backgroundScope.launch { vm.items.collect { } }
            runCurrent()
            vm.refresh(DashboardRefreshReason.SESSION)
            runCurrent()
            vm.updateContext(DashboardContext(sessionId = "s1"))

            vm.submit("p:a", "save", mapOf("note" to "hi"))
            runCurrent()
            assertTrue(vm.items.value.single().busy)
            vm.submit("p:a", "save", mapOf("note" to "again"))
            runCurrent()
            assertEquals(1, source.actionCalls.size)
            assertEquals("hi", source.actionCalls.single().third["note"])

            gate.complete(result("saved"))
            runCurrent()
            val item = vm.items.value.single()
            assertTrue(!item.busy)
            assertEquals(
                "saved",
                (item.state as ProviderDashboardState.Success).result.card.body.first().let { (it as TextBlockElement).text }
            )
    }

    @Test
    fun submit_failure_becomesError() = runTest(mainDispatcher) {
            val source = FakeSource(listOf(def("a", DashboardRefreshReason.SESSION)))
            source.actionImpl = { throw IllegalStateException("boom") }
            val vm = vm(source)
            backgroundScope.launch { vm.items.collect { } }
            runCurrent()
            vm.refresh(DashboardRefreshReason.SESSION)
            runCurrent()

            vm.submit("p:a", "save", emptyMap())
            runCurrent()

            val state = vm.items.value.single().state
            assertTrue(state is ProviderDashboardState.Error)
            assertEquals("boom", (state as ProviderDashboardState.Error).message)
    }

    @Test
    fun bindSession_switchesCallSummary() = runTest(mainDispatcher) {
            val summary = CallSummary(
                calls = 3,
                inputTokens = 10,
                outputTokens = 5,
                cachedInputTokens = 4,
                cacheCreationTokens = 0,
                errors = 0,
                avgTtfbMillis = null,
                avgDurationMillis = null,
                totalDurationMillis = 1200
            )
            val records = callRecords(summary)
            val source = FakeSource(listOf(def("a", DashboardRefreshReason.SESSION)))
            val vm = vm(source, records)
            backgroundScope.launch { vm.sessionSummary.collect { } }
            runCurrent()
            assertNull(vm.sessionSummary.value)

            vm.bindSession("s1")
            runCurrent()
            assertEquals(1200L, vm.sessionSummary.value?.totalDurationMillis)

            vm.bindSession(null)
            runCurrent()
            assertNull(vm.sessionSummary.value)
    }

    @Test
    fun items_hidePanelsWhoseSourceReturnsNull() = runTest(mainDispatcher) {
            val source = FakeSource(listOf(def("a", DashboardRefreshReason.SESSION), def("b", DashboardRefreshReason.SESSION)))
            source.renderImpl = { definition -> if (definition.localId == "a") null else result("b") }
            val vm = vm(source)
            backgroundScope.launch { vm.items.collect { } }
            runCurrent()

            vm.refresh(DashboardRefreshReason.SESSION)
            runCurrent()
            assertEquals(listOf("p:b"), vm.items.value.map { it.definition.key })

            source.renderImpl = { result("back") }
            vm.refresh(DashboardRefreshReason.SESSION)
            runCurrent()
            assertEquals(listOf("p:a", "p:b"), vm.items.value.map { it.definition.key })
    }

    @Test
    fun items_capAtVisibleLimitAndDropStaleDefinitions() = runTest(mainDispatcher) {
            val all = (1..5).map { def("d$it", DashboardRefreshReason.SESSION) }
            val source = FakeSource(all)
            val vm = vm(source)
            backgroundScope.launch { vm.items.collect { } }
            runCurrent()
            assertTrue(vm.items.value.isEmpty())
            vm.refresh(DashboardRefreshReason.SESSION)
            runCurrent()
            assertEquals(MAX_VISIBLE_PLUGIN_DASHBOARDS, vm.items.value.size)

            source.definitions.value = listOf(all[4])
            runCurrent()
            assertEquals(listOf("p:d5"), vm.items.value.map { it.definition.key })
    }
}