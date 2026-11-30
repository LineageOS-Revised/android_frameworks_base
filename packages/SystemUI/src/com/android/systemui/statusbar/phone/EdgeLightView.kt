/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.systemui.statusbar.phone

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.os.UserHandle
import android.provider.Settings
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.core.animation.doOnEnd
import com.android.settingslib.Utils

class EdgeLightView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private val glowPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
    private val corePaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
    private var color = 0
    private val animator =
        ValueAnimator.ofFloat(0f, 1f).apply {
            repeatCount = 2
            interpolator = LinearInterpolator()
            addUpdateListener { invalidate() }
            doOnEnd { visibility = GONE }
        }

    fun show() {
        if (
            Settings.Secure.getIntForUser(
                context.contentResolver,
                SETTING,
                0,
                UserHandle.USER_CURRENT,
            ) == 0
        ) {
            return
        }
        val color =
            Settings.Secure.getIntForUser(
                context.contentResolver,
                COLOR_SETTING,
                0,
                UserHandle.USER_CURRENT,
            )
        this.color = if (color == 0) Utils.getColorAccentDefaultColor(context) else color
        val thickness =
            Settings.Secure.getIntForUser(
                context.contentResolver,
                THICKNESS_SETTING,
                12,
                UserHandle.USER_CURRENT,
            ) * resources.displayMetrics.density
        corePaint.strokeWidth = thickness / 2
        glowPaint.strokeWidth = thickness
        glowPaint.maskFilter = BlurMaskFilter(thickness, BlurMaskFilter.Blur.NORMAL)
        animator.duration =
            6000L /
                Settings.Secure.getIntForUser(
                    context.contentResolver,
                    SPEED_SETTING,
                    3,
                    UserHandle.USER_CURRENT,
                )
                    .coerceAtLeast(1)
        visibility = VISIBLE
        animator.start()
    }

    fun hide() = animator.cancel()

    override fun onDraw(canvas: Canvas) {
        val inset = corePaint.strokeWidth
        val center = height / 2f
        val span = center * animator.animatedValue as Float
        if (span <= 0f) return
        val shader =
            LinearGradient(
                0f,
                center - span,
                0f,
                center + span,
                intArrayOf(Color.TRANSPARENT, color, color, Color.TRANSPARENT),
                floatArrayOf(0f, 0.2f, 0.8f, 1f),
                Shader.TileMode.CLAMP,
            )
        for (paint in arrayOf(glowPaint, corePaint)) {
            paint.shader = shader
            canvas.drawLine(inset, center - span, inset, center + span, paint)
            canvas.drawLine(width - inset, center - span, width - inset, center + span, paint)
        }
    }

    companion object {
        const val SETTING = "doze_edge_light"
        const val COLOR_SETTING = "doze_edge_light_color"
        const val THICKNESS_SETTING = "doze_edge_light_thickness"
        const val SPEED_SETTING = "doze_edge_light_speed"
    }
}
