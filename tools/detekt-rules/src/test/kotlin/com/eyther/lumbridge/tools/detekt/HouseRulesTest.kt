package com.eyther.lumbridge.tools.detekt

import dev.detekt.api.Config
import dev.detekt.test.lint
import kotlin.test.Test
import kotlin.test.assertEquals

class HouseRulesTest {

    @Test
    fun `update parameter must be oldState`() {
        val code = """
            fun f() {
                mutableState.update { oldState -> oldState }
                inputState.update { input -> input }
                inputState.update { it }
            }
        """.trimIndent()

        assertEquals(2, OldStateParameter(Config.empty).lint(code, compile = false).size)
    }

    @Test
    fun `launching inside update is a side effect`() {
        val code = """
            fun f() {
                mutableState.update { oldState ->
                    launch { save() }
                    oldState
                }
            }
        """.trimIndent()

        assertEquals(1, NoSideEffectInUpdate(Config.empty).lint(code, compile = false).size)
    }

    @Test
    fun `copy inside update is expanded`() {
        val code = """
            fun f() {
                mutableState.update { oldState ->
                    oldState.copy(
                        redirectTo = null,
                    )
                }
                inputState.update { oldState -> oldState.copy(planFilter = option) }
                results.updateState(mutableState) { result -> copy(items = result) }
            }
        """.trimIndent()

        assertEquals(2, ExpandedCopyInUpdate(Config.empty).lint(code, compile = false).size)
    }

    @Test
    fun `value stays on the line of its equals`() {
        val code = """
            val ok = when (x) {
                else -> 1
            }
            val broken =
                when (x) {
                    else -> 1
                }
            fun f() = g(
                name =
                    "x",
            )
        """.trimIndent()

        assertEquals(2, NoBreakAfterEquals(Config.empty).lint(code, compile = false).size)
    }

    @Test
    fun `two outcomes are if else, three are a when`() {
        val code = """
            fun f(x: Int) {
                if (x > 1) a() else b()
                if (x > 1) a() else if (x > 0) b() else c()
            }
        """.trimIndent()

        assertEquals(1, NoElseIfChain(Config.empty).lint(code, compile = false).size)
    }

    @Test
    fun `modifier comes first`() {
        val code = """
            fun f() {
                Text(modifier = Modifier, text = "a")
                Text(text = "a", modifier = Modifier)
            }
        """.trimIndent()

        assertEquals(1, ModifierFirst(Config.empty).lint(code, compile = false).size)
    }

    @Test
    fun `function type parameters are named`() {
        val code = """
            fun Screen(
                onEmailChanged: (email: String) -> Unit,
                onPasswordChanged: (String) -> Unit,
                onBack: () -> Unit,
                onPick: ((Int) -> Unit)?,
            ) = Unit
        """.trimIndent()

        assertEquals(2, NamedFunctionTypeParameters(Config.empty).lint(code, compile = false).size)
    }

    @Test
    fun `comments use no em dash and no block`() {
        val code = """
            // fine, plain
            // not fine — dash
            /* block */
            /** KDoc is not a block comment. */
            fun f() = Unit
        """.trimIndent()

        assertEquals(1, NoEmDashInComment(Config.empty).lint(code, compile = false).size)
        assertEquals(1, NoBlockComment(Config.empty).lint(code, compile = false).size)
    }

    @Test
    fun `no kdoc on properties`() {
        val code = """
            /** Header is fine. */
            data class State(
                /** Not here. */
                val a: Int,
            ) {
                /** Nor here. */
                val b = a
            }
        """.trimIndent()

        assertEquals(2, NoKDocOnProperty(Config.empty).lint(code, compile = false).size)
    }

    @Test
    fun `inner screens take values not the whole state`() {
        val code = """
            fun InnerLoginScreen(state: LoginState) = Unit
            fun InnerTasksScreen(viewModel: TasksScreenViewModelContract) = Unit
            fun InnerFeedScreen(listState: LazyListState) = Unit
            fun InnerHomeScreen(title: String, onBack: () -> Unit) = Unit
            @Composable
            private fun InnerLoginScreen(
                emailInput: TextInputState,
                onEmailInputChanged: (email: String) -> Unit,
            ) {
                DefaultScaffoldContainer(contentPadding = PaddingValues(start = 1))
            }
        """.trimIndent()

        assertEquals(2, NoViewModelInInnerScreen(Config.empty).lint(code, compile = false).size)
    }

    @Test
    fun `simple call checks`() {
        val code = """
            package com.eyther.lumbridge.features.tasks.presentation.screen

            fun f() {
                viewModelScope.launch { }
                x.takeIf { true }
                val y = z as? String
                CircularProgressIndicator()
                Instant.parse("x")
                koinViewModel(viewModelStoreOwner = owner)
            }
        """.trimIndent()

        assertEquals(1, NoViewModelScopeLaunch(Config.empty).lint(code, compile = false).size)
        assertEquals(1, NoTakeIf(Config.empty).lint(code, compile = false).size)
        assertEquals(1, NoSafeCast(Config.empty).lint(code, compile = false).size)
        assertEquals(1, NoCircularProgressIndicator(Config.empty).lint(code, compile = false).size)
        assertEquals(1, NoInstantParse(Config.empty).lint(code, compile = false).size)
        assertEquals(1, NoSharedViewModelInScreen(Config.empty).lint(code, compile = false).size)
    }

    @Test
    fun `helpers mappers and hosts keep their own calls`() {
        val helper = """
            package com.eyther.lumbridge.core.viewmodel.lifecycle

            fun ViewModel.launch(block: () -> Unit) = viewModelScope.launch(block = block)
        """.trimIndent()
        val mapper = """
            package com.eyther.lumbridge.features.tasks.data.network.mapper

            fun TaskResponse.toDomain() = TaskDomain(dueAt = Instant.parse(dueAt))
        """.trimIndent()
        val host = """
            package com.eyther.lumbridge.app.navigation

            fun AccountHost() {
                koinViewModel(viewModelStoreOwner = owner)
            }
        """.trimIndent()

        assertEquals(0, NoViewModelScopeLaunch(Config.empty).lint(helper, compile = false).size)
        assertEquals(0, NoInstantParse(Config.empty).lint(mapper, compile = false).size)
        assertEquals(0, NoSharedViewModelInScreen(Config.empty).lint(host, compile = false).size)
    }

    @Test
    fun `a handler logs itself first`() {
        val code = """
            class HomeViewModel : Contract() {
                override fun onOpen() {
                    logManager.debug(TAG, "📝 onOpen()")
                    if (busy) return
                }
                override fun onSave() {
                    if (busy) return
                    logManager.debug(TAG, "📝 onSave()")
                }
                override fun onClose() = close()
                override fun onRetry() {
                    logManager.debug(TAG, "📝 onOpen()")
                }
                private fun onlyHelping() = Unit
            }
            class Listener : Other() {
                override fun onEvent() = Unit
            }
        """.trimIndent()

        assertEquals(3, HandlerOpensWithLog(Config.empty).lint(code, compile = false).size)
    }

    @Test
    fun `log lines open with their emoji`() {
        val code = """
            fun f() {
                logManager.debug(TAG, "📝 onOpen()")
                logManager.error(TAG, "💥 Could not save.", error)
                logManager.debug(TAG, "onOpen()")
                logManager.error(TAG, "📝 Could not save.", error)
            }
        """.trimIndent()

        assertEquals(2, LogEmoji(Config.empty).lint(code, compile = false).size)
    }

    @Test
    fun `typed text stays out of the log`() {
        val code = """
            class NoteViewModel {
                fun onChanged(memberId: String, value: String, visible: Boolean) {
                    logManager.debug(TAG, "📝 a(id(${'$'}memberId), visible(${'$'}visible))")
                    logManager.debug(TAG, "📝 onChanged(${'$'}value)")
                    logManager.debug(TAG, "📝 onChanged(${'$'}{value.length})")
                }
            }
            class ServerAccess {
                fun fail(action: String) = logManager.error(TAG, "💥 A ${'$'}action failed.")
            }
        """.trimIndent()

        assertEquals(2, NoTypedTextInLog(Config.empty).lint(code, compile = false).size)
    }

    @Test
    fun `an if inside a loop is its own decision`() {
        val code = """
            fun f(items: List<Int>) {
                for (x in items) if (x > 1) a() else if (x > 0) b() else c()
            }
        """.trimIndent()

        assertEquals(1, NoElseIfChain(Config.empty).lint(code, compile = false).size)
    }

    @Test
    fun `lines end at one hundred columns`() {
        val fits = "// " + "x".repeat(97)
        val code = "package com.example.${"a".repeat(100)}\n\n$fits\n${fits}x\n"

        assertEquals(1, MaxLineLength(Config.empty).lint(code, compile = false).size)
    }

    @Test
    fun `only core draws spinners and modal sheets`() {
        val body = "fun f() {\n    CircularProgressIndicator()\n    ModalBottomSheet()\n}"
        val core = "package com.eyther.lumbridge.core.presentation.components.bottomsheet\n\n$body"
        val feature = "package com.eyther.lumbridge.features.tasks.presentation.components.bottomsheet" +
            "\n\n$body"

        listOf(core to 0, feature to 1).forEach { (code, findings) ->
            val spinners = NoCircularProgressIndicator(Config.empty).lint(code, compile = false)
            val sheets = NoModalBottomSheet(Config.empty).lint(code, compile = false)
            assertEquals(findings, spinners.size)
            assertEquals(findings, sheets.size)
        }
    }

    @Test
    fun `a host owns a navigator`() {
        val code = """
            @Composable
            fun MoneyHost() {
                val navigator = remember(state) { Navigator(state = state) }
            }
            @Composable
            private fun MoneySheetHost(navigator: Navigator) {
                navigator.goBack()
            }
            @Composable
            fun MoneyPage() = Unit
            fun apiHost() = "example.com"
        """.trimIndent()

        assertEquals(1, HostOwnsNavigator(Config.empty).lint(code, compile = false).size)
    }

    @Test
    fun `no repositories`() {
        val code = "interface TaskRepository\nclass TaskDataSource\nobject FeedRepository"

        assertEquals(2, NoRepository(Config.empty).lint(code, compile = false).size)
    }
}
