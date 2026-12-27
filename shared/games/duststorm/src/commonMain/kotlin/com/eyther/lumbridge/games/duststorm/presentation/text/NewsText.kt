package com.eyther.lumbridge.games.duststorm.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.duststorm.domain.model.StormCompanyDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormRoomDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormNews
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.news_arcade
import com.eyther.lumbridge.games.duststorm.generated.resources.news_attic
import com.eyther.lumbridge.games.duststorm.generated.resources.news_chilli
import com.eyther.lumbridge.games.duststorm.generated.resources.news_clock
import com.eyther.lumbridge.games.duststorm.generated.resources.news_combo
import com.eyther.lumbridge.games.duststorm.generated.resources.news_crawlers
import com.eyther.lumbridge.games.duststorm.generated.resources.news_crowned
import com.eyther.lumbridge.games.duststorm.generated.resources.news_dust
import com.eyther.lumbridge.games.duststorm.generated.resources.news_duster
import com.eyther.lumbridge.games.duststorm.generated.resources.news_garden
import com.eyther.lumbridge.games.duststorm.generated.resources.news_ghosts
import com.eyther.lumbridge.games.duststorm.generated.resources.news_got_up
import com.eyther.lumbridge.games.duststorm.generated.resources.news_kitchen
import com.eyther.lumbridge.games.duststorm.generated.resources.news_leftovers
import com.eyther.lumbridge.games.duststorm.generated.resources.news_lying
import com.eyther.lumbridge.games.duststorm.generated.resources.news_magnet
import com.eyther.lumbridge.games.duststorm.generated.resources.news_no_dawn
import com.eyther.lumbridge.games.duststorm.generated.resources.news_ring
import com.eyther.lumbridge.games.duststorm.generated.resources.news_stampede
import com.eyther.lumbridge.games.duststorm.generated.resources.news_start
import com.eyther.lumbridge.games.duststorm.generated.resources.news_start_bright
import com.eyther.lumbridge.games.duststorm.generated.resources.news_visitors
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun newsText(news: StormNews, bright: Boolean): String = when (news) {
    is StormNews.Started ->
        stringResource(if (bright) Res.string.news_start_bright else news.room.startsText)
    is StormNews.NewCompany -> stringResource(news.company.arrivesText)
    is StormNews.BossAwake -> stringResource(news.boss.awakeText)
    is StormNews.Lying -> stringResource(Res.string.news_lying, stringResource(news.item.nameText))
    is StormNews.Combo -> stringResource(Res.string.news_combo, news.count)
    is StormNews.Crowned -> stringResource(Res.string.news_crowned)
    is StormNews.Stampede -> stringResource(Res.string.news_stampede)
    is StormNews.Ring -> stringResource(Res.string.news_ring)
    is StormNews.GotUp -> stringResource(Res.string.news_got_up)
    is StormNews.Magnet -> stringResource(Res.string.news_magnet)
    is StormNews.Duster -> stringResource(Res.string.news_duster)
    is StormNews.Clock -> stringResource(Res.string.news_clock)
    is StormNews.Chilli -> stringResource(Res.string.news_chilli)
    is StormNews.NoDawn -> stringResource(Res.string.news_no_dawn)
}

private val StormRoomDomain.startsText: StringResource
    get() = when (this) {
        StormRoomDomain.LIVING_ROOM -> Res.string.news_start
        StormRoomDomain.KITCHEN -> Res.string.news_kitchen
        StormRoomDomain.ATTIC -> Res.string.news_attic
        StormRoomDomain.GARDEN -> Res.string.news_garden
    }

private val StormCompanyDomain.arrivesText: StringResource
    get() = when (this) {
        StormCompanyDomain.DUST -> Res.string.news_dust
        StormCompanyDomain.GHOSTS -> Res.string.news_ghosts
        StormCompanyDomain.ARCADE -> Res.string.news_arcade
        StormCompanyDomain.VISITORS -> Res.string.news_visitors
        StormCompanyDomain.LEFTOVERS -> Res.string.news_leftovers
        StormCompanyDomain.CRAWLERS -> Res.string.news_crawlers
    }
