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
        id = "street",
        title = PictureTitleDomain.STREET,
        palette = listOf(
            0xFF8EC5E2, 0xFFB9DDED, 0xFFFBE6C8, 0xFFFFD66B, 0xFFFFFFFF, 0xFF5B9A62,
            0xFF9CC97A, 0xFFD9C3A0, 0xFFF2B5A0, 0xFFC24F45, 0xFF3E6E8E, 0xFFEFC75E,
            0xFFA9C7B5, 0xFF8B5E3C,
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
        id = "bloom",
        title = PictureTitleDomain.BIG_BLOOM,
        palette = listOf(
            0xFFF4E9F5, 0xFF5A3E7A, 0xFF7B5AA3, 0xFFFFD66B, 0xFFFFFFFF, 0xFFE4577B,
            0xFFF28CA6, 0xFFF9C0CD, 0xFF2F8F88, 0xFF74C2B4, 0xFF2E2550, 0xFFA98BD0,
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
)
