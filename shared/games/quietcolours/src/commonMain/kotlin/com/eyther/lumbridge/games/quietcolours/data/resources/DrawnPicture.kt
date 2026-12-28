package com.eyther.lumbridge.games.quietcolours.data.resources

import com.eyther.lumbridge.games.quietcolours.domain.model.PictureTitleDomain

/** What a picture's file leaves out. The file is named after [id]. */
internal class DrawnPicture(
    val id: String,
    val title: PictureTitleDomain,
    val palette: List<Long>,
)

// In the order of the gallery, so that no two alike hang together.
internal val DrawnPictures = BigPictures + HardestPictures + listOf(
    DrawnPicture(
        id = "torii",
        title = PictureTitleDomain.TORII,
        palette = listOf(
            0xFF2C2347, 0xFF4A2A5C, 0xFF343566, 0xFF46325F, 0xFF463F7E, 0xFF8A2F52,
            0xFF2B5A5B, 0xFFA32A3A, 0xFF6A4D8F, 0xFF7D5296, 0xFF6F6485, 0xFFA3588F,
            0xFF8D6FA6, 0xFFB8638A, 0xFFE2492F, 0xFF5B8F6C, 0xFFDC6D7C, 0xFFA48FA6,
            0xFFFF7A4A, 0xFFE58A7D, 0xFFF49368, 0xFFE9A63C, 0xFFFBBD72, 0xFFFFD98A,
            0xFFFFF1C4,
        ),
    ),
    DrawnPicture(
        id = "poppies",
        title = PictureTitleDomain.POPPIES,
        palette = listOf(
            0xFF33232F, 0xFF28533F, 0xFFA81F2C, 0xFF5B4A9E, 0xFF96403A, 0xFF45794A,
            0xFFDC3A30, 0xFFC4573C, 0xFF4A7FB0, 0xFF8A74C8, 0xFF5F9548, 0xFFD9689A,
            0xFFFB6A4A, 0xFF4F9FD8, 0xFF86AD62, 0xFF8FABC9, 0xFFD6A650, 0xFF7CBBE5,
            0xFFC4AEE8, 0xFFB4C966, 0xFFECC766, 0xFFD9CBBF, 0xFFABD6EE, 0xFFD3E5EF,
            0xFFFBF1DC, 0xFFFFFFFF,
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
        id = "pagoda",
        title = PictureTitleDomain.PAGODA,
        palette = listOf(
            0xFF4A2A34, 0xFF35505F, 0xFF6B4247, 0xFFA6302C, 0xFF4D6B78, 0xFF3C7566,
            0xFFD8492F, 0xFFC65B86, 0xFF6381B1, 0xFF8C8792, 0xFF5F9A88, 0xFF7F9CC6,
            0xFF5FA3D3, 0xFFE88BAB, 0xFF8FB7B4, 0xFFB7B0AE, 0xFF86BFE2, 0xFFF0B64A,
            0xFFF7B7CB, 0xFFB3D9EC, 0xFFC9D8EE, 0xFFF8E4BF, 0xFFFFDFE6, 0xFFDCEBEA,
            0xFFFBE6D2, 0xFFFFFAF4,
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
        id = "alley",
        title = PictureTitleDomain.ALLEY,
        palette = listOf(
            0xFF241A2B, 0xFF1D2248, 0xFF36242F, 0xFF28324F, 0xFF34345A, 0xFF2F3A6E,
            0xFF5A3632, 0xFF3B4A66, 0xFF50486C, 0xFF3D4A80, 0xFF4F5A93, 0xFF8A5038,
            0xFF3F6FA0, 0xFF6C6A8C, 0xFF62779A, 0xFFD8402F, 0xFF8A6F9C, 0xFFB5762F,
            0xFFA97B62, 0xFFC9824F, 0xFFFF7A4D, 0xFFF4A547, 0xFFE2B04A, 0xFFFFD879,
            0xFFFFF0C0,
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
        id = "falls",
        title = PictureTitleDomain.FALLS,
        palette = listOf(
            0xFF2B3A49, 0xFF153F3C, 0xFF4B3A38, 0xFF455566, 0xFF23614B, 0xFF7A5A46,
            0xFF1C6A7C, 0xFF657480, 0xFF3D8553, 0xFF2A8F99, 0xFF8D9594, 0xFF74AB54,
            0xFFF08A9A, 0xFF55B7B3, 0xFFB9B8A6, 0xFFB5CF62, 0xFFA3D0A4, 0xFF93D8C8,
            0xFFA5D6DE, 0xFFF7C75E, 0xFFD9ECC6, 0xFFD6EEF0, 0xFFF6F3CF, 0xFFFFFFFF,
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
        id = "village",
        title = PictureTitleDomain.VILLAGE,
        palette = listOf(
            0xFF3A2A30, 0xFF5D3F38, 0xFF2C4A5C, 0xFF77543C, 0xFF48707A, 0xFFA67C52,
            0xFF7D86BA, 0xFF5E8FB5, 0xFF6F979A, 0xFFEF6F38, 0xFFA49BD2, 0xFF8FA6D2,
            0xFFF19D4A, 0xFFA0B4D8, 0xFF8FBCD6, 0xFFB9BFE0, 0xFFC3D2EA, 0xFFE3CFE0,
            0xFFFFCF6A, 0xFFE8D5B8, 0xFFFBDCCB, 0xFFE2EAF6, 0xFFF8E9EA, 0xFFFFECCB,
            0xFFFFFFFF,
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
        id = "bouquet",
        title = PictureTitleDomain.BOUQUET,
        palette = listOf(
            0xFF4F1A38, 0xFF24414D, 0xFF7F2447, 0xFF1F5A4C, 0xFF335663, 0xFF33548F,
            0xFFA63A62, 0xFFB23855, 0xFF3F7F5B, 0xFFC9522E, 0xFFD4648A, 0xFFB98A5E,
            0xFF7597C9, 0xFFEA7D3C, 0xFF7BA968, 0xFFEE94AC, 0xFFD9B07D, 0xFFF7A84F,
            0xFFB4CB8B, 0xFFFAC4CA, 0xFFFDD07E, 0xFFEAD9BF, 0xFFFFE6DF, 0xFFFFF5E0,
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
        id = "carp",
        title = PictureTitleDomain.CARP,
        palette = listOf(
            0xFF2F3440, 0xFF4A3035, 0xFF7C1F2E, 0xFF8E2434, 0xFF1F5560, 0xFF3D5A42,
            0xFF5D6166, 0xFFB52D33, 0xFF2F7279, 0xFFDC452F, 0xFF66864C, 0xFF4F9391,
            0xFF8B8A86, 0xFF8F9A68, 0xFFF2704A, 0xFFF47B3C, 0xFF9DB05A, 0xFFBCB8AA,
            0xFFC7B98A, 0xFFFBB04D, 0xFFA9CDB9, 0xFFFAD27A, 0xFFF4D9AE, 0xFFFDECCB,
            0xFFFFFAF0,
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
        id = "terraces",
        title = PictureTitleDomain.TERRACES,
        palette = listOf(
            0xFF22504A, 0xFF5E4338, 0xFF33688F, 0xFF3A7450, 0xFF5F8590, 0xFF4F8FB3,
            0xFF66984F, 0xFF8197B0, 0xFFC59A5C, 0xFF7FA8CF, 0xFF7FB7CC, 0xFF9CBB58,
            0xFFA9B0C9, 0xFF93BCD6, 0xFFF6B795, 0xFFB4C8DC, 0xFFFBC69B, 0xFFCFD877,
            0xFFFDCF8F, 0xFFF2D3C4, 0xFFCFE0DF, 0xFFE6DCD6, 0xFFFFE2A8, 0xFFFFF7D9,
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
        id = "castle",
        title = PictureTitleDomain.CASTLE,
        palette = listOf(
            0xFF2A2C4C, 0xFF333F63, 0xFF543A4E, 0xFF4A4A8C, 0xFF3D5A62, 0xFF4C5C80,
            0xFF5D5A78, 0xFF6F66A8, 0xFF587A6C, 0xFFB0528A, 0xFF77738E, 0xFF7F78AE,
            0xFF928DA2, 0xFF9C86C0, 0xFF8494B6, 0xFF88A077, 0xFFDC7FAB, 0xFFB1A9B4,
            0xFFD0A3C8, 0xFFF5AECB, 0xFFF2BD5C, 0xFFD6CBE0, 0xFFF4C5C6, 0xFFFFDBE6,
            0xFFFFF3D6, 0xFFFDF4EA,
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
        id = "douro",
        title = PictureTitleDomain.DOURO,
        palette = listOf(
            0xFF3A2C36, 0xFF5A3A6E, 0xFF7C4A34, 0xFF46603A, 0xFF20607A, 0xFFB8573A,
            0xFF8F66A3, 0xFFAA6B43, 0xFF3585A0, 0xFF6F8B42, 0xFFD56A3F, 0xFF8B86AB,
            0xFFC99A5B, 0xFF69B0BD, 0xFFA9A3C0, 0xFFA3AE4E, 0xFF6DB3D6, 0xFFDCB98D,
            0xFFE3BD74, 0xFFD8C3B4, 0xFFA8D3DF, 0xFFF3CD95, 0xFFFBDCA6, 0xFFE6E6CF,
            0xFFF9E6C0, 0xFFFFF4DE,
        ),
    ),
    DrawnPicture(
        id = "irises",
        title = PictureTitleDomain.IRISES,
        palette = listOf(
            0xFF3B2F7F, 0xFF5A3D38, 0xFF1F5147, 0xFF5D4A9C, 0xFF5A4FB8, 0xFF2F7A56,
            0xFFA46F49, 0xFF8470C4, 0xFF5B9A75, 0xFF4D9A9C, 0xFF8A86DC, 0xFFC08A5C,
            0xFF63A656, 0xFFAB97DE, 0xFF8DBD88, 0xFF80BFB2, 0xFFEE9DBB, 0xFFDCAE7C,
            0xFFA0CB5E, 0xFFD3C2F0, 0xFFB3D49A, 0xFFF9CF4E, 0xFFE3EDC4, 0xFFF1E6FA,
            0xFFFBF3CC,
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
)
