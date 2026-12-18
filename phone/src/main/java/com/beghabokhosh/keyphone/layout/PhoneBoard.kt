package com.beghabokhosh.keyphone.layout

/**
 * Key placement / board geometry — direct port of the reference zip's
 * `computeBoard()` + `SPRITES` (natural sprite sizes are 187 px tall at
 * 180 px per em; widths scale per key size).
 */

data class SpriteSpec(val file: String, val wU: Float, val hU: Float)

/** sprite natural sizes / 180 (reference: w: SPRITE_W[n] / 180, h: 187 / 180). */
val SPRITES: Map<Float, SpriteSpec> = listOf(
    1f to SpriteSpec("front-1u.webp", 176f / 180f, 187f / 180f),
    1.25f to SpriteSpec("front-1_25u.webp", 216f / 180f, 187f / 180f),
    1.5f to SpriteSpec("front-1_5u.webp", 252f / 180f, 187f / 180f),
    1.75f to SpriteSpec("front-1_75u.webp", 288f / 180f, 187f / 180f),
    2f to SpriteSpec("front-2u.webp", 340f / 180f, 187f / 180f),
    2.25f to SpriteSpec("front-2_25u.webp", 380f / 180f, 187f / 180f),
    3.75f to SpriteSpec("front-3_75u.webp", 636f / 180f, 187f / 180f),
    4f to SpriteSpec("front-4u.webp", 684f / 180f, 187f / 180f),
    6.25f to SpriteSpec("front-6_25u.webp", 1120f / 180f, 187f / 180f),
).toMap()

data class PlacedKey(
    val def: KeyDef,
    val c: Float,   // column origin in u
    val r: Int,     // row index
    val n: Float,   // width in u
    val leftU: Float,
    val topU: Float,
    val sprite: SpriteSpec,
)

data class PhoneBoard(
    val cols: Int,
    val nrows: Int,
    val W: Float,
    val H: Float,
    val OX: Float,
    val OY: Float,
    val CASE_W: Float,
    val CASE_H: Float,
    val PAD: Float,
    val THICK: Float,
    val placed: List<PlacedKey>,
    val drawOrder: List<PlacedKey>,
    val byId: Map<String, PlacedKey>,
    val byPhysCode: Map<String, PlacedKey>,
)

fun computeBoard(orientation: Orientation, lang: Lang, layer: Layer): PhoneBoard {
    val spec = getLayout(orientation, lang, layer)
    val cols = spec.cols
    val nrows = spec.rows.size

    val isPortrait = orientation == Orientation.PORTRAIT
    val mx = if (isPortrait) 0.34f else 0.44f
    val myTop = if (isPortrait) 0.52f else 0.56f
    val myBot = if (isPortrait) 0.34f else 0.38f
    val thick = if (isPortrait) 0.36f else 0.42f
    val pad = PhoneMetrics.PAD_X

    val keybedW = cols.toFloat()
    val keybedH = nrows * PhoneMetrics.ROW_PITCH
    val caseW = keybedW + 2 * mx
    val caseH = keybedH + myTop + myBot
    val w = caseW + 2 * pad
    val h = caseH + thick + 2 * pad

    val ox = pad + mx
    val oy = pad + myTop

    val placed = ArrayList<PlacedKey>(spec.rows.sumOf { it.keys.size })
    spec.rows.forEachIndexed { r, row ->
        var c = row.offsetU
        for (def in row.keys) {
            val n = def.w
            val sprite = SPRITES[n] ?: SPRITES.getValue(1f)
            val cx = ox + c + n / 2
            val baseY = oy + (r + 0.5f) * PhoneMetrics.ROW_PITCH
            placed.add(
                PlacedKey(
                    def = def,
                    c = c,
                    r = r,
                    n = n,
                    leftU = cx - sprite.wU / 2,
                    topU = baseY - sprite.hU * PhoneMetrics.BASE_CY_FRAC,
                    sprite = sprite,
                ),
            )
            c += n
        }
    }

    val drawOrder = placed.sortedWith(compareBy({ it.r }, { it.c }))
    val byId = placed.associateBy { it.def.id }
    val byPhysCode = LinkedHashMap<String, PlacedKey>()
    for (p in placed) {
        val code = p.def.physCode ?: continue
        if (!byPhysCode.containsKey(code)) byPhysCode[code] = p
    }

    return PhoneBoard(
        cols = cols,
        nrows = nrows,
        W = w,
        H = h,
        OX = ox,
        OY = oy,
        CASE_W = caseW,
        CASE_H = caseH,
        PAD = pad,
        THICK = thick,
        placed = placed,
        drawOrder = drawOrder,
        byId = byId,
        byPhysCode = byPhysCode,
    )
}
