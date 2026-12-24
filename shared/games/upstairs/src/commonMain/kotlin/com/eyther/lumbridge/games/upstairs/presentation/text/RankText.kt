package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.RankDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_ace
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_ace_name
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_eight
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_eight_name
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_five
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_five_name
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_four
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_four_name
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_jack
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_jack_name
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_king
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_king_name
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_nine
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_nine_name
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_queen
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_queen_name
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_seven
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_seven_name
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_six
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_six_name
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_ten
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_ten_name
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_three
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_three_name
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_two
import com.eyther.lumbridge.games.upstairs.generated.resources.rank_two_name

// The name of a card, and what is printed on it.
internal val RankDomain.words: RankWords
    get() = when (this) {
        RankDomain.TWO -> RankWords(
            name = Res.string.rank_two_name,
            letter = Res.string.rank_two,
        )
        RankDomain.THREE -> RankWords(
            name = Res.string.rank_three_name,
            letter = Res.string.rank_three,
        )
        RankDomain.FOUR -> RankWords(
            name = Res.string.rank_four_name,
            letter = Res.string.rank_four,
        )
        RankDomain.FIVE -> RankWords(
            name = Res.string.rank_five_name,
            letter = Res.string.rank_five,
        )
        RankDomain.SIX -> RankWords(
            name = Res.string.rank_six_name,
            letter = Res.string.rank_six,
        )
        RankDomain.SEVEN -> RankWords(
            name = Res.string.rank_seven_name,
            letter = Res.string.rank_seven,
        )
        RankDomain.EIGHT -> RankWords(
            name = Res.string.rank_eight_name,
            letter = Res.string.rank_eight,
        )
        RankDomain.NINE -> RankWords(
            name = Res.string.rank_nine_name,
            letter = Res.string.rank_nine,
        )
        RankDomain.TEN -> RankWords(
            name = Res.string.rank_ten_name,
            letter = Res.string.rank_ten,
        )
        RankDomain.JACK -> RankWords(
            name = Res.string.rank_jack_name,
            letter = Res.string.rank_jack,
        )
        RankDomain.QUEEN -> RankWords(
            name = Res.string.rank_queen_name,
            letter = Res.string.rank_queen,
        )
        RankDomain.KING -> RankWords(
            name = Res.string.rank_king_name,
            letter = Res.string.rank_king,
        )
        RankDomain.ACE -> RankWords(
            name = Res.string.rank_ace_name,
            letter = Res.string.rank_ace,
        )
    }
