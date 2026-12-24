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
        id = "lake",
        title = PictureTitleDomain.LAKE,
        palette = listOf(
            0xFF21344C, 0xFF613948, 0xFF2A4A53, 0xFF43477C, 0xFF325C4F, 0xFF396066,
            0xFF61558E, 0xFF4D7953, 0xFF82669A, 0xFFA26347, 0xFF507B6F, 0xFFA5698E,
            0xFFAB7481, 0xFF7C88B7, 0xFFC8728C, 0xFFB58678, 0xFF879F5C, 0xFFDC8D8F,
            0xFFE48B80, 0xFFAAAACD, 0xFFE6A47A, 0xFFBEB6B2, 0xFFCDB3EE, 0xFFFDCA67,
            0xFFE6D6DC, 0xFFFCEFD4,
        ),
    ),
    DrawnPicture(
        id = "aurora",
        title = PictureTitleDomain.AURORA,
        palette = listOf(
            0xFF121F47, 0xFF182644, 0xFF1C305F, 0xFF284676, 0xFF2D5772, 0xFF7C4942,
            0xFF52509E, 0xFF24727B, 0xFF775AB4, 0xFFBB483D, 0xFFA16ABD, 0xFF2C9687,
            0xFF6F92BD, 0xFFCB7FC3, 0xFF74A3B2, 0xFF50BC94, 0xFF91B2D4, 0xFFE39BC9,
            0xFFB2CDE2, 0xFFFCC65F, 0xFF9BE6A7, 0xFFD4E6EF, 0xFFD8EDE7, 0xFFFFECBA,
        ),
    ),
    DrawnPicture(
        id = "island",
        title = PictureTitleDomain.ISLAND,
        palette = listOf(
            0xFF2E6DAD, 0xFFC33F7F, 0xFF2B7BAD, 0xFF488254, 0xFFE8584A, 0xFF3C97C0,
            0xFFD07A50, 0xFFE86AA3, 0xFF519CD5, 0xFF8E97C0, 0xFFC28F6F, 0xFF74B5E0,
            0xFFB9B3BC, 0xFFDBAE87, 0xFFF7A8C8, 0xFF9BC7DF, 0xFFC5D4E5, 0xFFF8CAB4,
            0xFFDBD3C9, 0xFFF8DAC6, 0xFFE9E4E0, 0xFFFFF9EF,
        ),
    ),
    DrawnPicture(
        id = "garden",
        title = PictureTitleDomain.GARDEN,
        palette = listOf(
            0xFF5B3A3C, 0xFF772F34, 0xFF4B5F72, 0xFFB5333A, 0xFFB5453A, 0xFF826A68,
            0xFFDB513F, 0xFF5B9080, 0xFF739F81, 0xFF759BAF, 0xFF9A9978, 0xFF7EA561,
            0xFFE184A0, 0xFF99A7C7, 0xFFE89857, 0xFF93B388, 0xFF93B6BF, 0xFFA4B8B6,
            0xFFB1C378, 0xFFF3A9BC, 0xFFFAC8D2, 0xFFD0D6E6, 0xFFF3DCB4, 0xFFF8DED5,
            0xFFDFECE8, 0xFFFAE8DB,
        ),
    ),
    DrawnPicture(
        id = "tram",
        title = PictureTitleDomain.TRAM,
        palette = listOf(
            0xFF393441, 0xFF495060, 0xFF33614A, 0xFF39677D, 0xFFBF5D43, 0xFFD9503F,
            0xFFD8675F, 0xFF6293A3, 0xFFA28D88, 0xFF659FB6, 0xFF7DA35D, 0xFFB9A59C,
            0xFFE29B2C, 0xFF8FBF9F, 0xFFE9A94F, 0xFF84BEE0, 0xFF86C2CD, 0xFFF2B632,
            0xFFF1B3A2, 0xFFA4D0E5, 0xFFDED2C0, 0xFFC5DFE3, 0xFFFFD98A, 0xFFF6DFAE,
            0xFFFFF2DE,
        ),
    ),
    DrawnPicture(
        id = "cove",
        title = PictureTitleDomain.COVE,
        palette = listOf(
            0xFF2F5F6B, 0xFF34607D, 0xFFA64B3C, 0xFF537852, 0xFF2F88A3, 0xFF628997,
            0xFFA58072, 0xFFD76A4E, 0xFF51988B, 0xFF73938A, 0xFF74965A, 0xFF4AA6B8,
            0xFFD78492, 0xFF77A797, 0xFF77A8AD, 0xFF96AF63, 0xFFE39D56, 0xFFB0B76B,
            0xFF71C5CF, 0xFF7DC3E0, 0xFFE9B19D, 0xFFB3D9D8, 0xFFF8D47A, 0xFFF0DCB5,
            0xFFDEE5D9, 0xFFF9EBD7,
        ),
    ),
    DrawnPicture(
        id = "lavender",
        title = PictureTitleDomain.LAVENDER,
        palette = listOf(
            0xFF4F3D8A, 0xFF34506C, 0xFF6C4B3C, 0xFF305C4C, 0xFF624CA1, 0xFF735AB3,
            0xFF856AC0, 0xFFC56449, 0xFF608E5B, 0xFF967ACC, 0xFF8291C0, 0xFFB88F5E,
            0xFFA68AD5, 0xFF9FA866, 0xFFB89CDE, 0xFF7AB0D9, 0xFFB7ACC7, 0xFFCBAEE9,
            0xFF92C0DE, 0xFFD9BE82, 0xFFACD0E3, 0xFFC7D7D7, 0xFFF6DEB7, 0xFFF0E1CE,
        ),
    ),
    DrawnPicture(
        id = "lighthouse",
        title = PictureTitleDomain.LIGHTHOUSE,
        palette = listOf(
            0xFF493E51, 0xFF265078, 0xFF484A79, 0xFF97343F, 0xFF6F5964, 0xFF376D90,
            0xFF7C648F, 0xFFD1493F, 0xFF4386A1, 0xFF987296, 0xFF9D766C, 0xFF768AAA,
            0xFFB58199, 0xFF5EA2B3, 0xFFC78A9A, 0xFFA4B164, 0xFFD89D9B, 0xFFDEA794,
            0xFFD3BFC4, 0xFFF3BF9A, 0xFFFFD766, 0xFFC7E1E5, 0xFFFBE3A6, 0xFFF4F3EA,
        ),
    ),
    DrawnPicture(
        id = "library",
        title = PictureTitleDomain.LIBRARY,
        palette = listOf(
            0xFF3A2430, 0xFF313259, 0xFF5B3A3F, 0xFF453D68, 0xFF41477B, 0xFF84323E,
            0xFF34556E, 0xFF7A4A6D, 0xFF895540, 0xFF655D8D, 0xFFB5453A, 0xFF9C6447,
            0xFF836893, 0xFF4E7F6F, 0xFFA9704B, 0xFFB27F99, 0xFFD1795A, 0xFF6FA0A0,
            0xFFC58B60, 0xFF6FA65B, 0xFF73A393, 0xFFDB8D43, 0xFFF3C669, 0xFFEBD7B1,
            0xFFF7EFE0,
        ),
    ),
    DrawnPicture(
        id = "canyon",
        title = PictureTitleDomain.CANYON,
        palette = listOf(
            0xFF40316B, 0xFF265250, 0xFF623D79, 0xFF8D3F4E, 0xFF385A90, 0xFF7D4681,
            0xFFAD4E4C, 0xFF9B5587, 0xFF537FA8, 0xFFB76088, 0xFFC5624B, 0xFFD26B8A,
            0xFF68985F, 0xFFD87A52, 0xFFE87F82, 0xFFDD858B, 0xFF7FA3BC, 0xFF90AD64,
            0xFFF08F7A, 0xFFE99860, 0xFFBAAEA7, 0xFFFBC07B, 0xFFFFDD98, 0xFFFFF3CF,
        ),
    ),
    DrawnPicture(
        id = "tulips",
        title = PictureTitleDomain.TULIPS,
        palette = listOf(
            0xFF503F49, 0xFFB03348, 0xFF925045, 0xFF7855A4, 0xFF4F8356, 0xFFD24657,
            0xFF9C7BC4, 0xFFE4626A, 0xFFD06CA5, 0xFF6C9A5C, 0xFFE97841, 0xFFE38D5C,
            0xFFF38681, 0xFFE29834, 0xFF76B4D5, 0xFF9AB869, 0xFFC3A7DF, 0xFFF2A8C8,
            0xFFF4B744, 0xFF97C9E1, 0xFFF9BE88, 0xFFB4D9E6, 0xFFFCD373, 0xFFD4E1E4,
            0xFFF6EDD6, 0xFFEDEEE9,
        ),
    ),
    DrawnPicture(
        id = "autumn",
        title = PictureTitleDomain.AUTUMN,
        palette = listOf(
            0xFF3F2B36, 0xFF7D3C34, 0xFF7A4D45, 0xFF944137, 0xFFB34539, 0xFFA85038,
            0xFFC5563B, 0xFFBD5E3B, 0xFFD3683C, 0xFFCD7340, 0xFFE1793D, 0xFFBD9470,
            0xFFE08742, 0xFFE89647, 0xFFEDA64F, 0xFFD6B184, 0xFFF1B864, 0xFFF7C04F,
            0xFFF4C773, 0xFFF6D28B, 0xFFF3D39C, 0xFFF9E3B2,
        ),
    ),
)
