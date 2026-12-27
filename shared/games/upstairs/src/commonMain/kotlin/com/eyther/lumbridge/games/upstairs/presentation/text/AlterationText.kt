package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.AlterationDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_banquet_table
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_banquet_table_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_basement
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_basement_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_blank_wall
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_blank_wall_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_card_table
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_card_table_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_cellar
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_cellar_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_chimney_letterbox
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_chimney_letterbox_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_clearance_sign
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_clearance_sign_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_complaints_box
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_complaints_box_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_deep_pockets
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_deep_pockets_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_dumb_waiter
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_dumb_waiter_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_false_wall
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_false_wall_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_handrail
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_handrail_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_laundry_chute
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_laundry_chute_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_longer_table
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_longer_table_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_longest_table
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_longest_table_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_more_varnish
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_more_varnish_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_motor
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_motor_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_revolving_door
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_revolving_door_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_sale_sign
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_sale_sign_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_savings_jar
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_savings_jar_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_second_handrail
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_second_handrail_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_tenants_union
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_tenants_union_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_varnish
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_varnish_does
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_wall_safe
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_wall_safe_does

// What is built, and what it changes.
internal val AlterationDomain.words: Words
    get() = when (this) {
        AlterationDomain.LONGER_TABLE -> Words(
            name = Res.string.alteration_longer_table,
            does = Res.string.alteration_longer_table_does,
        )
        AlterationDomain.LONGEST_TABLE -> Words(
            name = Res.string.alteration_longest_table,
            does = Res.string.alteration_longest_table_does,
        )
        AlterationDomain.SALE_SIGN -> Words(
            name = Res.string.alteration_sale_sign,
            does = Res.string.alteration_sale_sign_does,
        )
        AlterationDomain.CLEARANCE_SIGN -> Words(
            name = Res.string.alteration_clearance_sign,
            does = Res.string.alteration_clearance_sign_does,
        )
        AlterationDomain.REVOLVING_DOOR -> Words(
            name = Res.string.alteration_revolving_door,
            does = Res.string.alteration_revolving_door_does,
        )
        AlterationDomain.MOTOR -> Words(
            name = Res.string.alteration_motor,
            does = Res.string.alteration_motor_does,
        )
        AlterationDomain.VARNISH -> Words(
            name = Res.string.alteration_varnish,
            does = Res.string.alteration_varnish_does,
        )
        AlterationDomain.MORE_VARNISH -> Words(
            name = Res.string.alteration_more_varnish,
            does = Res.string.alteration_more_varnish_does,
        )
        AlterationDomain.DEEP_POCKETS -> Words(
            name = Res.string.alteration_deep_pockets,
            does = Res.string.alteration_deep_pockets_does,
        )
        AlterationDomain.CHIMNEY_LETTERBOX -> Words(
            name = Res.string.alteration_chimney_letterbox,
            does = Res.string.alteration_chimney_letterbox_does,
        )
        AlterationDomain.HANDRAIL -> Words(
            name = Res.string.alteration_handrail,
            does = Res.string.alteration_handrail_does,
        )
        AlterationDomain.SECOND_HANDRAIL -> Words(
            name = Res.string.alteration_second_handrail,
            does = Res.string.alteration_second_handrail_does,
        )
        AlterationDomain.LAUNDRY_CHUTE -> Words(
            name = Res.string.alteration_laundry_chute,
            does = Res.string.alteration_laundry_chute_does,
        )
        AlterationDomain.DUMB_WAITER -> Words(
            name = Res.string.alteration_dumb_waiter,
            does = Res.string.alteration_dumb_waiter_does,
        )
        AlterationDomain.SAVINGS_JAR -> Words(
            name = Res.string.alteration_savings_jar,
            does = Res.string.alteration_savings_jar_does,
        )
        AlterationDomain.WALL_SAFE -> Words(
            name = Res.string.alteration_wall_safe,
            does = Res.string.alteration_wall_safe_does,
        )
        AlterationDomain.BLANK_WALL -> Words(
            name = Res.string.alteration_blank_wall,
            does = Res.string.alteration_blank_wall_does,
        )
        AlterationDomain.FALSE_WALL -> Words(
            name = Res.string.alteration_false_wall,
            does = Res.string.alteration_false_wall_does,
        )
        AlterationDomain.CARD_TABLE -> Words(
            name = Res.string.alteration_card_table,
            does = Res.string.alteration_card_table_does,
        )
        AlterationDomain.BANQUET_TABLE -> Words(
            name = Res.string.alteration_banquet_table,
            does = Res.string.alteration_banquet_table_does,
        )
        AlterationDomain.BASEMENT -> Words(
            name = Res.string.alteration_basement,
            does = Res.string.alteration_basement_does,
        )
        AlterationDomain.CELLAR -> Words(
            name = Res.string.alteration_cellar,
            does = Res.string.alteration_cellar_does,
        )
        AlterationDomain.COMPLAINTS_BOX -> Words(
            name = Res.string.alteration_complaints_box,
            does = Res.string.alteration_complaints_box_does,
        )
        AlterationDomain.TENANTS_UNION -> Words(
            name = Res.string.alteration_tenants_union,
            does = Res.string.alteration_tenants_union_does,
        )
    }
