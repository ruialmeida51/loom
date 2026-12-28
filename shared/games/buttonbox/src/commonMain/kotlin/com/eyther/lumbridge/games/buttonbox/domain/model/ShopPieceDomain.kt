package com.eyther.lumbridge.games.buttonbox.domain.model

/** What Aunt Odile's rooms get back, one for every drawer tidied and in this order. */
enum class ShopPieceDomain(val room: RoomDomain) {
    WINDOW(RoomDomain.SHOP),
    LAMP(RoomDomain.SHOP),
    WALLPAPER(RoomDomain.SHOP),
    FLOOR(RoomDomain.SHOP),
    COUNTER(RoomDomain.SHOP),
    DRAWERS(RoomDomain.SHOP),
    CAT(RoomDomain.SHOP),
    FABRICS(RoomDomain.SHOP),
    MACHINE(RoomDomain.SHOP),
    PLANT(RoomDomain.SHOP),
    MANNEQUIN(RoomDomain.SHOP),
    CUSTOMER(RoomDomain.SHOP),
    TABLE(RoomDomain.WORKROOM),
    SKYLIGHT(RoomDomain.WORKROOM),
    WALLS(RoomDomain.WORKROOM),
    THREADS(RoomDomain.WORKROOM),
    BOARDS(RoomDomain.WORKROOM),
    RAIL(RoomDomain.WORKROOM),
    IRON(RoomDomain.WORKROOM),
    PATTERNS(RoomDomain.WORKROOM),
    RADIO(RoomDomain.WORKROOM),
    SWAN(RoomDomain.WORKROOM),
    WARDROBE(RoomDomain.WORKROOM),
    TENANT(RoomDomain.WORKROOM),
}
