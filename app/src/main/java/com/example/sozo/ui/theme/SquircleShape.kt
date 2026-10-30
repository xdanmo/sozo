package com.example.sozo.ui.theme

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * A superellipse (squircle) shape: |x/rx|^n + |y/ry|^n = 1
 *
 * Each corner is drawn as a quarter of this curve, with straight edges between corners.
 * The reach is clamped to half the card size so you never set a per-card value by hand.
 *
 * @param rx Horizontal corner reach
 * @param ry Vertical corner reach
 * @param n  Superellipse exponent. n=2 is an ellipse, n=3 gives the iOS-like squircle.
 * @param roundTop Whether to round top corners
 * @param roundBottom Whether to round bottom corners
 */
class SquircleShape(
    private val rx: Dp = 48.dp,
    private val ry: Dp = 44.dp,
    private val n: Float = 3f,
    private val roundTop: Boolean = true,
    private val roundBottom: Boolean = true,
) : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val e = 2f / n

        fun rxPx(on: Boolean) =
            if (on) minOf(with(density) { rx.toPx() }, size.width / 2) else 0f

        fun ryPx(on: Boolean) =
            if (on) minOf(with(density) { ry.toPx() }, size.height / 2) else 0f

        val path = Path()
        var started = false

        fun corner(
            cx: Float, cy: Float,
            sx: Float, sy: Float,
            cornerRx: Float, cornerRy: Float,
            reverse: Boolean,
        ) {
            for (i in 0..STEPS) {
                val t = i / STEPS.toFloat()
                val u = (if (reverse) 1f - t else t) * (PI / 2).toFloat()
                val x = cx + sx * cornerRx * abs(cos(u)).pow(e)
                val y = cy + sy * cornerRy * abs(sin(u)).pow(e)
                if (!started) {
                    path.moveTo(x, y)
                    started = true
                } else {
                    path.lineTo(x, y)
                }
            }
        }

        val w = size.width
        val h = size.height
        val tx = rxPx(roundTop)
        val ty = ryPx(roundTop)
        val bx = rxPx(roundBottom)
        val by = ryPx(roundBottom)

        // top-left: left edge → top edge
        corner(tx, ty, -1f, -1f, tx, ty, false)
        // top-right: top edge → right edge
        corner(w - tx, ty, 1f, -1f, tx, ty, true)
        // bottom-right: right edge → bottom edge
        corner(w - bx, h - by, 1f, 1f, bx, by, false)
        // bottom-left: bottom edge → left edge
        corner(bx, h - by, -1f, 1f, bx, by, true)

        path.close()
        return Outline.Generic(path)
    }

    private companion object {
        const val STEPS = 20
    }
}
