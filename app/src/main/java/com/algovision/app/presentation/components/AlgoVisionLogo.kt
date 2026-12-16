package com.algovision.app.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.algovision.app.presentation.theme.AccentCyan
import com.algovision.app.presentation.theme.AccentPurple
import com.algovision.app.presentation.theme.BgPrimary
import com.algovision.app.presentation.theme.BorderFocus
import com.algovision.app.presentation.theme.BorderSubtle
import com.algovision.app.presentation.theme.TextPrimary

@Composable
fun AlgoVisionLogo(
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(9.dp),
        color = BgPrimary,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height

                val root = Offset(w * 0.5f, h * 0.20f)
                val left = Offset(w * 0.26f, h * 0.56f)
                val right = Offset(w * 0.74f, h * 0.56f)
                val l1 = Offset(w * 0.14f, h * 0.86f)
                val l2 = Offset(w * 0.38f, h * 0.86f)
                val r1 = Offset(w * 0.62f, h * 0.86f)
                val r2 = Offset(w * 0.86f, h * 0.86f)

                val stroke = 1.8.dp.toPx()
                drawLine(BorderFocus, root, left, strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(BorderFocus, root, right, strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(BorderFocus, left, l1, strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(BorderFocus, left, l2, strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(BorderFocus, right, r1, strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(BorderFocus, right, r2, strokeWidth = stroke, cap = StrokeCap.Round)

                drawCircle(AccentPurple, radius = w * 0.11f, center = root)
                drawCircle(AccentCyan, radius = w * 0.085f, center = left)
                drawCircle(AccentPurple, radius = w * 0.085f, center = right)
                drawCircle(TextPrimary, radius = w * 0.065f, center = l1)
                drawCircle(AccentCyan, radius = w * 0.065f, center = l2)
                drawCircle(TextPrimary, radius = w * 0.065f, center = r1)
                drawCircle(AccentCyan, radius = w * 0.065f, center = r2)
            }
        }
    }
}
