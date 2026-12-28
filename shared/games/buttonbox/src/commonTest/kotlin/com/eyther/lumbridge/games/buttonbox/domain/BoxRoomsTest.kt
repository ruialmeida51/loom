package com.eyther.lumbridge.games.buttonbox.domain

import com.eyther.lumbridge.games.buttonbox.domain.model.BoxSaveDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.RoomDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.ShopPieceDomain
import kotlin.test.Test
import kotlin.test.assertEquals

class BoxRoomsTest {

    private val shopSize = ShopPieceDomain.entries.count { it.room == RoomDomain.SHOP }

    @Test
    fun theWorkroomOpensOnceTheShopHasEverythingBack() {
        val almost = BoxSaveDomain(drawer = shopSize)
        val done = BoxSaveDomain(drawer = shopSize + 1)

        assertEquals(listOf(RoomDomain.SHOP), almost.rooms)
        assertEquals(shopSize, done.shop.size)
        assertEquals(listOf(RoomDomain.SHOP, RoomDomain.WORKROOM), done.rooms)
    }

    @Test
    fun aBoxWithEverythingBackKeepsBothRooms() {
        val save = BoxSaveDomain(drawer = 90)

        assertEquals(ShopPieceDomain.entries, save.shop)
        assertEquals(RoomDomain.entries, save.rooms)
    }
}
