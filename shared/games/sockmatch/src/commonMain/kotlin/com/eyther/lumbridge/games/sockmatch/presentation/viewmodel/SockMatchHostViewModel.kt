package com.eyther.lumbridge.games.sockmatch.presentation.viewmodel

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.sockmatch.domain.model.LaunderetteThingDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockHelperDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockNewsDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockTrickDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.WashDomain
import com.eyther.lumbridge.games.sockmatch.domain.usecase.GetSockSaveUseCase
import com.eyther.lumbridge.games.sockmatch.domain.usecase.SaveSocksUseCase
import com.eyther.lumbridge.games.sockmatch.domain.wash.SockGame
import com.eyther.lumbridge.games.sockmatch.presentation.viewmodel.contracts.SockMatchHostViewModelContract
import com.eyther.lumbridge.games.sockmatch.presentation.viewmodel.contracts.SockMatchState
import com.eyther.lumbridge.games.sockmatch.presentation.viewmodel.contracts.SockNotice
import kotlin.time.Clock
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val TAG = "SockMatchHostViewModel"
private const val NOTICE_MILLIS = 2_800L
private const val INTRODUCTION_MILLIS = 6_000L

class SockMatchHostViewModel(
    private val getSockSaveUseCase: GetSockSaveUseCase,
    private val saveSocksUseCase: SaveSocksUseCase,
    private val logManager: LogManager,
) : SockMatchHostViewModelContract() {

    private val saveMutex = Mutex()
    private var game: SockGame? = null
    private var unseen = emptyList<SockNewsDomain>()
    private var pokes = 0
    private var noticeJob: Job? = null
    private val mutableState = MutableStateFlow(SockMatchState())

    override val state = mutableState.asStateFlow()

    init {
        launch {
            game = SockGame(getSockSaveUseCase())
            publish()
        }
    }

    override fun takeNews(): List<SockNewsDomain> = unseen.also { unseen = emptyList() }

    override fun onOpened(endless: Boolean, fresh: Boolean) {
        logManager.debug(TAG, "📝 onOpened(endless($endless), fresh($fresh))")

        val current = game ?: return
        unseen = emptyList()
        current.onOpened(
            endless = endless,
            fresh = fresh,
            seed = Clock.System.now().toEpochMilliseconds().toInt(),
        )
        mutableState.update { oldState ->
            oldState.copy(
                deal = oldState.deal + 1,
            )
        }
        publish()
        save()
        current.wash?.let(::introduction)?.let { notice ->
            tell(notice = notice, millis = INTRODUCTION_MILLIS)
        }
    }

    override fun onTaken(id: Int) {
        logManager.debug(TAG, "📝 onTaken(id($id))")

        change { onTaken(id) }
    }

    override fun onUndo() {
        logManager.debug(TAG, "📝 onUndo()")

        change { onUndo() }
    }

    override fun onHelper(helper: SockHelperDomain) {
        logManager.debug(TAG, "📝 onHelper(helper($helper))")

        if (!change { onHelper(helper) }) tell(SockNotice.NothingStarted)
    }

    override fun onCatPoked() {
        logManager.debug(TAG, "📝 onCatPoked()")

        val cat = state.value.wash?.cat ?: return
        tell(SockNotice.CatPoked(turn = pokes, foldsLeft = cat.foldsLeft))
        pokes++
    }

    override fun onBought(thing: LaunderetteThingDomain) {
        logManager.debug(TAG, "📝 onBought(thing($thing))")

        change { onBought(thing) }
    }

    // What the first wash of its kind has to say.
    private fun introduction(wash: WashDomain): SockNotice? = when {
        !wash.untouched || wash.endless -> null
        wash.number == 1 -> SockNotice.HowTo
        else -> SockTrickDomain.newIn(wash.number)?.let { trick -> SockNotice.NewTrick(trick) }
    }

    private fun change(move: SockGame.() -> Boolean): Boolean {
        val current = game ?: return false
        if (!current.move()) return false
        val news = current.takeNews()
        unseen = unseen + news
        news.mapNotNull { item -> notice(news = item, folds = current.wash?.folds ?: 0) }
            .lastOrNull()?.let { notice -> tell(notice) }
        publish()
        save()
        return true
    }

    private fun notice(news: SockNewsDomain, folds: Int): SockNotice? = when (news) {
        is SockNewsDomain.Folded, is SockNewsDomain.Tumbled, is SockNewsDomain.Thawed,
        is SockNewsDomain.LineFell -> null
        is SockNewsDomain.RareFound -> SockNotice.RareFound(news.rare)
        is SockNewsDomain.Loaded -> SockNotice.MoreWashing(folds)
        is SockNewsDomain.Chaired -> SockNotice.ToTheChair(folds)
        is SockNewsDomain.Named -> SockNotice.Named(news.kind)
        is SockNewsDomain.HelperFound -> SockNotice.HelperFound(news.helper)
        is SockNewsDomain.CatLeft -> SockNotice.CatLeft
    }

    private fun tell(notice: SockNotice, millis: Long = NOTICE_MILLIS) {
        noticeJob?.cancel()
        showNotice(notice)
        noticeJob = launch {
            delay(millis)
            showNotice(null)
        }
    }

    private fun showNotice(notice: SockNotice?) = mutableState.update { oldState ->
        oldState.copy(
            notice = notice,
        )
    }

    private fun publish() {
        val current = game ?: return
        mutableState.update { oldState ->
            oldState.copy(
                ready = true,
                progress = current.progress,
                wash = current.wash,
            )
        }
    }

    // One at a time and always the latest, and finished even when the page closes meanwhile.
    private fun save() {
        launch {
            withContext(NonCancellable) {
                saveMutex.withLock {
                    val current = game ?: return@withLock
                    saveSocksUseCase(current.progress)
                }
            }
        }
    }
}
