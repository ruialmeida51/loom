package com.eyther.lumbridge.games.duststorm.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.duststorm.domain.model.StormCompanyDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormNews
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.news_arcade
import com.eyther.lumbridge.games.duststorm.generated.resources.news_combo
import com.eyther.lumbridge.games.duststorm.generated.resources.news_crowned
import com.eyther.lumbridge.games.duststorm.generated.resources.news_duster
import com.eyther.lumbridge.games.duststorm.generated.resources.news_ghosts
import com.eyther.lumbridge.games.duststorm.generated.resources.news_got_up
import com.eyther.lumbridge.games.duststorm.generated.resources.news_magnet
import com.eyther.lumbridge.games.duststorm.generated.resources.news_no_dawn
import com.eyther.lumbridge.games.duststorm.generated.resources.news_start
import com.eyther.lumbridge.games.duststorm.generated.resources.news_start_bright
import com.eyther.lumbridge.games.duststorm.generated.resources.news_visitors
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun newsText(news: StormNews, bright: Boolean): String = when (news) {
    is StormNews.BulbGone ->
        stringResource(if (bright) Res.string.news_start_bright else Res.string.news_start)
    is StormNews.NewCompany -> stringResource(news.company.arrivesText)
    is StormNews.BossAwake -> stringResource(news.boss.awakeText)
    is StormNews.Crowned -> stringResource(Res.string.news_crowned)
    is StormNews.Combo -> stringResource(Res.string.news_combo, news.count)
    is StormNews.GotUp -> stringResource(Res.string.news_got_up)
    is StormNews.Magnet -> stringResource(Res.string.news_magnet)
    is StormNews.Duster -> stringResource(Res.string.news_duster)
    is StormNews.NoDawn -> stringResource(Res.string.news_no_dawn)
}

private val StormCompanyDomain.arrivesText: StringResource
    get() = when (this) {
        StormCompanyDomain.DUST -> Res.string.news_start
        StormCompanyDomain.GHOSTS -> Res.string.news_ghosts
        StormCompanyDomain.ARCADE -> Res.string.news_arcade
        StormCompanyDomain.VISITORS -> Res.string.news_visitors
    }
