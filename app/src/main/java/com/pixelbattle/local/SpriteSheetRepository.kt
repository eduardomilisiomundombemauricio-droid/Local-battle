package com.pixelbattle.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.util.LruCache

/**
 * Carrega spritesheets PNG RGBA de 60 frames.
 *
 * Convenção: assets/sprites/<fighter_id>/<clip>.png
 * Cada folha é uma grelha de 10 colunas x 6 linhas, com fundo transparente.
 * Quando um recurso ainda não existe, devolve false para permitir o desenho de reserva.
 */
class SpriteSheetRepository(context: Context) {
    companion object {
        const val FRAME_COUNT = 60
        const val COLUMNS = 10
        const val ROWS = 6
        const val FRAME_WIDTH = 256
        const val FRAME_HEIGHT = 256
    }

    private val assets = context.applicationContext.assets
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val cache = object : LruCache<String, Bitmap>(24 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    fun drawFrame(
        canvas: Canvas,
        fighterId: String,
        clip: String,
        frameIndex: Int,
        destination: RectF,
        mirrorHorizontally: Boolean = false
    ): Boolean {
        val key = "sprites/$fighterId/$clip.png"
        val bitmap = cache.get(key) ?: decode(key)?.also { cache.put(key, it) } ?: return false
        if (bitmap.width % COLUMNS != 0 || bitmap.height % ROWS != 0) return false

        val frameWidth = bitmap.width / COLUMNS
        val frameHeight = bitmap.height / ROWS
        val frame = Math.floorMod(frameIndex, FRAME_COUNT)
        val source = Rect(
            (frame % COLUMNS) * frameWidth,
            (frame / COLUMNS) * frameHeight,
            (frame % COLUMNS + 1) * frameWidth,
            (frame / COLUMNS + 1) * frameHeight
        )

        if (mirrorHorizontally) {
            val save = canvas.save()
            canvas.scale(-1f, 1f, destination.centerX(), destination.centerY())
            canvas.drawBitmap(bitmap, source, destination, paint)
            canvas.restoreToCount(save)
        } else {
            canvas.drawBitmap(bitmap, source, destination, paint)
        }
        return true
    }

    private fun decode(path: String): Bitmap? = runCatching {
        assets.open(path).use { input ->
            BitmapFactory.decodeStream(input)
        }
    }.getOrNull()
}
