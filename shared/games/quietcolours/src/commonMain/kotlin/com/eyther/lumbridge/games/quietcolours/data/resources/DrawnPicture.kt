package com.eyther.lumbridge.games.quietcolours.data.resources

import com.eyther.lumbridge.games.quietcolours.domain.model.PictureTitleDomain

/** What a picture's file leaves out. The file is named after [id]. */
internal class DrawnPicture(
    val id: String,
    val title: PictureTitleDomain,
    val palette: List<Long>,
)

internal val DrawnPictures = listOf(
    DrawnPicture(
        id = "ghosts",
        title = PictureTitleDomain.GHOST_NIGHT,
        palette = listOf(
            0xFF3B2F5C, 0xFF4C3D73, 0xFF6B4A3F, 0xFF573A33, 0xFF8C3F5E, 0xFF6E2F4B,
            0xFFF4F1FF, 0xFFD8D2F2, 0xFF221A36, 0xFFF2A3B8, 0xFFF6C652, 0xFFEE8B3C,
            0xFFC96A2A, 0xFF7FBF6A, 0xFF4E8F57, 0xFFA9E0E6, 0xFF6FB9C9, 0xFF9A6B46,
            0xFF7C5236, 0xFFD9504C, 0xFFFFF1D2, 0xFF6A5AA0,
        ),
    ),
    DrawnPicture(
        id = "christmas",
        title = PictureTitleDomain.CHRISTMAS,
        palette = listOf(
            0xFF7E3F49, 0xFF944E56, 0xFFA8754B, 0xFF8C5E3A, 0xFF2F6E4F, 0xFF43895F,
            0xFFF6C84C, 0xFFD8473F, 0xFFFFF4DF, 0xFF27355F, 0xFFF5FAFF, 0xFFB9604A,
            0xFFD07D62, 0xFF6B4A44, 0xFFF58B3C, 0xFFF2A7AE, 0xFF5B93B5, 0xFF6C6670,
            0xFF2C2430,
        ),
    ),
    DrawnPicture(
        id = "spring",
        title = PictureTitleDomain.HOT_SPRING,
        palette = listOf(
            0xFFF8D9C4, 0xFFF3BFAE, 0xFFF59A7E, 0xFF7C93B8, 0xFFA3B7D3, 0xFFFFFDF8,
            0xFF3F6E5C, 0xFF5F9476, 0xFF7CC8C9, 0xFFA5DEDA, 0xFF54A9B0, 0xFF8B8595,
            0xFF6E687A, 0xFFA9A3B2, 0xFFB07C50, 0xFF8E603B, 0xFFCB9A6C, 0xFF33262B,
            0xFFF39CAA, 0xFFF28C3A, 0xFF6FA850, 0xFFD2504B, 0xFFFFF0D8, 0xFFF4C552,
            0xFF9A6844, 0xFF7A4F33, 0xFFB49BD0,
        ),
    ),
    DrawnPicture(
        id = "dog",
        title = PictureTitleDomain.GOOD_DOG,
        palette = listOf(
            0xFFCFE3E8, 0xFFB9D3DB, 0xFFD9A877, 0xFFC48F5F, 0xFFE08A73, 0xFFC46D5A,
            0xFFE9A85C, 0xFFC98440, 0xFFFFF8EC, 0xFF3A2A28, 0xFFF2A3A8, 0xFFD3504A,
            0xFFF4C654, 0xFF6E9F63, 0xFF9CC47F, 0xFF5C86B8, 0xFFB39AD0,
        ),
    ),
    DrawnPicture(
        id = "arcade",
        title = PictureTitleDomain.LAST_COIN,
        palette = listOf(
            0xFF2A2150, 0xFF3A2F6B, 0xFF1D183A, 0xFF57D3DC, 0xFFF0609E, 0xFFFFD54A,
            0xFF8FE066, 0xFFFF8E48, 0xFFFFF4DC, 0xFF15112B, 0xFFD94A5C, 0xFFA9354A,
            0xFF3F78D0, 0xFF2D58A3, 0xFFEFA557, 0xFFCE7F38, 0xFFFFFFFF, 0xFF9AA0C0,
        ),
    ),
    DrawnPicture(
        id = "treehouse",
        title = PictureTitleDomain.TREE_HOUSE,
        palette = listOf(
            0xFF1D2B4F, 0xFF30477A, 0xFF4A6A9C, 0xFFFFEDB3, 0xFF2F6B5B, 0xFF4B9072,
            0xFF7DB887, 0xFF6B4431, 0xFF8F6044, 0xFFC08A58, 0xFFA06C44, 0xFFFFD067,
            0xFFD65A4E, 0xFFFFF4DC, 0xFF1A2138, 0xFFB58A62, 0xFFEE96A4, 0xFF58A6A6,
            0xFF3E7A55,
        ),
    ),
    DrawnPicture(
        id = "wizard",
        title = PictureTitleDomain.FROG_WIZARD,
        palette = listOf(
            0xFF4B5A73, 0xFF5E6F8A, 0xFF3C485E, 0xFF8A5A38, 0xFF6B4329, 0xFFA87245,
            0xFF6D4C9C, 0xFF53377D, 0xFFF5C451, 0xFFFFF1D6, 0xFF7DB65B, 0xFF5B9446,
            0xFFCFE3A0, 0xFF251E30, 0xFFF29AB0, 0xFFCF4B4B, 0xFF4F86C0, 0xFF4FB3A5,
            0xFFB9E05A, 0xFFCFE8EC, 0xFFEC8D45, 0xFF8D93A6, 0xFFB98A5E, 0xFF1F2A52,
        ),
    ),
    DrawnPicture(
        id = "ufo",
        title = PictureTitleDomain.COW_CASE,
        palette = listOf(
            0xFF1B2445, 0xFF2C3A68, 0xFF41538A, 0xFFF7EFA6, 0xFFE3E07C, 0xFFA9B6C6,
            0xFF7C8CA3, 0xFF9FE0D2, 0xFF7CCB6B, 0xFF1F4A46, 0xFF2F6659, 0xFF3C6B4E,
            0xFFFFFDF6, 0xFF141A30, 0xFFF2A0A8, 0xFFB98B58, 0xFF98703F, 0xFFE9964B,
            0xFF8A5B40, 0xFFD94F4A, 0xFFF3BF4B, 0xFF4F7FA8,
        ),
    ),
    DrawnPicture(
        id = "frogs",
        title = PictureTitleDomain.FROG_BAND,
        palette = listOf(
            0xFF26365F, 0xFF3D5488, 0xFFFFE9A6, 0xFF3F8C94, 0xFF6FB8B2, 0xFF4E8F57,
            0xFF79B56A, 0xFF9CCB5B, 0xFFEAF0B8, 0xFF23303F, 0xFFD9594C, 0xFFB9743F,
            0xFFF2C14E, 0xFFF29CB0, 0xFFFFFBEF, 0xFF7A5236,
        ),
    ),
    DrawnPicture(
        id = "whale",
        title = PictureTitleDomain.WHALE_VILLAGE,
        palette = listOf(
            0xFFF9D9C0, 0xFFF4B8A5, 0xFFFFF0C2, 0xFF3F6C8F, 0xFF5B8DAE, 0xFFDCEBEA,
            0xFFA9C6CC, 0xFF22384C, 0xFF7FAE6B, 0xFF4C7F57, 0xFFD2574A, 0xFFFFF7E8,
            0xFFF2BE55, 0xFF9CC7B4, 0xFFEFA3A6, 0xFF8A5B40, 0xFFFFFFFF, 0xFFA894C8,
        ),
    ),
    DrawnPicture(
        id = "fox",
        title = PictureTitleDomain.FOREST_NAP,
        palette = listOf(
            0xFFF6DDB8, 0xFFE9B777, 0xFF7A4A35, 0xFF99634A, 0xFFB9683C, 0xFFE2703A,
            0xFFF0A23E, 0xFFC9443A, 0xFFF6CF63, 0xFFE5813F, 0xFFFFF6E8, 0xFF5B3328,
            0xFFF0A79B, 0xFF7E9A5B, 0xFF8FB7B3,
        ),
    ),
    DrawnPicture(
        id = "noodles",
        title = PictureTitleDomain.NOODLE_SHOP,
        palette = listOf(
            0xFF232A4D, 0xFF3B4170, 0xFF4E5A94, 0xFFFFD873, 0xFFFBE7BE, 0xFFD64B45,
            0xFF7E2B33, 0xFF9B6242, 0xFF6E4433, 0xFF3F9C98, 0xFFA8D8C6, 0xFFF0879B,
            0xFFFFFDF5, 0xFF363C5E, 0xFF6C7FB8, 0xFF1B1F36, 0xFFF08A4B, 0xFF6FA35E,
            0xFFE9A25A,
        ),
    ),
    DrawnPicture(
        id = "otters",
        title = PictureTitleDomain.OTTERS,
        palette = listOf(
            0xFF4E9DB5, 0xFF33778F, 0xFFBFE3E6, 0xFF8A5A3F, 0xFFD9B48F, 0xFF3C2A26,
            0xFF5A3B34, 0xFF5E8B4A, 0xFF92B85A, 0xFFF2A07B, 0xFFFFF6E6, 0xFFE8654F,
            0xFFF2A9A0, 0xFFF4C95D, 0xFF9A86C4,
        ),
    ),
    DrawnPicture(
        id = "bricks",
        title = PictureTitleDomain.BRICK_PLANTS,
        palette = listOf(
            0xFFF3E3D3, 0xFFE6CFB9, 0xFFB9804F, 0xFF9A6539, 0xFF4E9A57, 0xFF86C06A,
            0xFF2F6B45, 0xFF7A4E36, 0xFF9C6B4A, 0xFFF39DB7, 0xFFD86A94, 0xFFFFFFFF,
            0xFFF6C545, 0xFFD9503F, 0xFF4F8FC4, 0xFFA9B2B8, 0xFF3A3A44, 0xFFA78BD0,
        ),
    ),
    DrawnPicture(
        id = "octopus",
        title = PictureTitleDomain.OCTOPUS_TEA,
        palette = listOf(
            0xFF1F4A63, 0xFF2D6A80, 0xFF4C95A3, 0xFFEBCF9C, 0xFFD4B07A, 0xFFE2705E,
            0xFFF7B8A0, 0xFFC24E4A, 0xFFFFF6E2, 0xFF23303F, 0xFFF0BC4E, 0xFF7FC8BE,
            0xFFF29BB0, 0xFF9C86C9, 0xFF6FA867, 0xFF9A6644, 0xFF5D8CC9,
        ),
    ),
    DrawnPicture(
        id = "cat",
        title = PictureTitleDomain.WINDOWSILL,
        palette = listOf(
            0xFFE9D9C6, 0xFFFFFDF6, 0xFF2F3E6B, 0xFF4C5F96, 0xFFF8DE8D, 0xFF5E8F5A,
            0xFFC4574E, 0xFFE78A6B, 0xFFB98A62, 0xFFE59A4B, 0xFFFFF1DC, 0xFFF0A7A7,
            0xFFA8612A,
        ),
    ),
    DrawnPicture(
        id = "mushroom",
        title = PictureTitleDomain.MUSHROOM_HOUSE,
        palette = listOf(
            0xFFCBE4DC, 0xFFA9CDB6, 0xFF7FAF6A, 0xFF4F8558, 0xFFD8503F, 0xFFB23A33,
            0xFFFFF4E1, 0xFFF3DEBB, 0xFFD9B98C, 0xFF6A4A8A, 0xFF8C5C3C, 0xFFF2C04E,
            0xFFFFE79B, 0xFFA79C96, 0xFFF0A8B0, 0xFF43302E, 0xFF5E8FB8, 0xFFB79AD6,
        ),
    ),
    DrawnPicture(
        id = "street",
        title = PictureTitleDomain.STREET,
        palette = listOf(
            0xFF8EC5E2, 0xFFB9DDED, 0xFFFBE6C8, 0xFFFFD66B, 0xFFFFFFFF, 0xFF5B9A62,
            0xFF9CC97A, 0xFFD9C3A0, 0xFFF2B5A0, 0xFFC24F45, 0xFF3E6E8E, 0xFFEFC75E,
            0xFFA9C7B5, 0xFF8B5E3C,
        ),
    ),
    DrawnPicture(
        id = "shelf",
        title = PictureTitleDomain.PLANT_SHELF,
        palette = listOf(
            0xFFF6EADB, 0xFFEFDCC5, 0xFF8A5C3A, 0xFFB98052, 0xFFFFF9EE, 0xFF3F7D4E,
            0xFF7DB46C, 0xFFD9694F, 0xFF3D4A63, 0xFFE98BA6, 0xFFF5C95A, 0xFFF2A65A,
            0xFF6FA9B5, 0xFF8C7BC0,
        ),
    ),
    DrawnPicture(
        id = "tea",
        title = PictureTitleDomain.TEATIME,
        palette = listOf(
            0xFFF7E3D4, 0xFFD9A877, 0xFFF2A7A0, 0xFFFFFFFF, 0xFF6FA8A0, 0xFFFFF6E6,
            0xFFD9594C, 0xFFF3C96B, 0xFF7A4A2B, 0xFFE0B070,
        ),
    ),
    DrawnPicture(
        id = "bloom",
        title = PictureTitleDomain.BIG_BLOOM,
        palette = listOf(
            0xFFF4E9F5, 0xFF5A3E7A, 0xFF7B5AA3, 0xFFFFD66B, 0xFFFFFFFF, 0xFFE4577B,
            0xFFF28CA6, 0xFFF9C0CD, 0xFF2F8F88, 0xFF74C2B4, 0xFF2E2550, 0xFFA98BD0,
        ),
    ),
)
