package com.beghabokhosh.keytv.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.beghabokhosh.keytv.layout.KeyKind

/** Loads the nine front-facing keycap sprites shipped in assets/sprites. */
class SpriteStore(context: Context) {

    private val bitmaps = HashMap<KeyKind, Bitmap>()

    init {
        val files = mapOf(
            KeyKind.K1 to "front-1u.webp",
            KeyKind.K1_25 to "front-1_25u.webp",
            KeyKind.K1_5 to "front-1_5u.webp",
            KeyKind.K1_75 to "front-1_75u.webp",
            KeyKind.K2 to "front-2u.webp",
            KeyKind.K2_25 to "front-2_25u.webp",
            KeyKind.K3_75 to "front-3_75u.webp",
            KeyKind.K4 to "front-4u.webp",
            KeyKind.K6_25 to "front-6_25u.webp",
        )
        for ((kind, name) in files) {
            try {
                context.assets.open("sprites/$name").use { stream ->
                    BitmapFactory.decodeStream(stream)?.let { bitmaps[kind] = it }
                }
            } catch (_: Exception) {
                // Renderer falls back to a flat keycap fill.
            }
        }
    }

    fun get(kind: KeyKind): Bitmap? = bitmaps[kind]
}
