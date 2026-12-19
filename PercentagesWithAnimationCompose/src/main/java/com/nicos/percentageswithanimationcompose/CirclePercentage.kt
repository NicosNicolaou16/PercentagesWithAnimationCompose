package com.nicos.percentageswithanimationcompose

import androidx.compose.animation.core.Animatable
import androidx.annotation.FloatRange
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nicos.percentageswithanimationcompose.utils.percentageTextFormatter.formatPercentageText

/**
 * @param currentPercentage - The current value of the progress Percentage (current value must be less than or equal to maximum value currentValue >= 0 && currentValue <= maximumValue)
 * @param maxPercentage - The maximum value of the progress Percentage (maximum value must be greater than or equal to 0)
 * @param circleSize - The size of the circle, default value is 100.dp
 * @param percentageAnimationDuration - The duration of the animation (percentage animation duration must be greater than or equal to 0)
 * @param circlePercentageBackgroundColor - The background color of the circle, default value is LightGray
 * @param circlePercentageColor - The color of the circle, default value is Black
 * @param circleStrokeBackgroundWidth - The width of the circle stroke in dp, default value is 4
 * @param centerTextStyle - The text style of the center text
 * @param showPercentageSymbol - Shows the value as a percentage of maxPercentage with a % sign, default value is false
 * */
@Composable
public fun CirclePercentage(
    @FloatRange(
        from = 0.0,
        to = Float.MAX_VALUE.toDouble()
    )
    currentPercentage: Float,
    @FloatRange(
        from = 0.0,
        to = Float.MAX_VALUE.toDouble()
    )
    maxPercentage: Float,
    circleSize: Dp = 100.dp,
    percentageAnimationDuration: Int = 1_500,
    circlePercentageBackgroundColor: Color = Color.LightGray,
    circlePercentageColor: Color = Color.Black,
    circleStrokeBackgroundWidth: Float = 4F,
    centerTextStyle: TextStyle,
    showPercentageSymbol: Boolean = false,
) {
    assert(currentPercentage >= 0) { "Current value must be greater than or equal to 0" }
    assert(currentPercentage <= maxPercentage) { "Current value must be less than or equal to maximum value" }
    assert(percentageAnimationDuration >= 0) { "Percentage animation duration must be greater than or equal to 0" }
    assert(circleSize >= 0.dp) { "Circular size must be greater than or equal to 0" }
    assert(circleStrokeBackgroundWidth > 0) { "Circle stroke background width must be greater than 0" }

    // The value to animate to: clamped, and 0 when maxPercentage is 0 (no division by zero)
    val target = if (maxPercentage > 0f) currentPercentage.coerceIn(0f, maxPercentage) else 0f

    // Starts at 0, so the circle still animates in when it first appears
    val animatedPercentage = remember { Animatable(0f) }

    // Runs whenever the target changes (currentPercentage or maxPercentage)
    LaunchedEffect(target) {
        animatedPercentage.animateTo(
            targetValue = target,
            animationSpec = tween(
                durationMillis = percentageAnimationDuration,
                easing = FastOutSlowInEasing
            ),
        )
    }

    Box(contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(circleSize)) {
            // Only reads state; the sweep comes from the same value as the text
            val sweepAngle =
                if (maxPercentage > 0f) animatedPercentage.value / maxPercentage * 360f else 0f

            drawCircle(
                color = circlePercentageBackgroundColor,
                style = Stroke(width = circleStrokeBackgroundWidth.dp.toPx()),
                radius = size.minDimension / 2,
                center = Offset(size.width / 2, size.height / 2)
            )

            drawArc(
                color = circlePercentageColor,
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = true,
                size = Size(size.width, size.height),
                topLeft = Offset(0f, 0f)
            )
        }
        // Same value as the arc, in the same frame
        Text(
            text = formatPercentageText(
                currentPercentage = animatedPercentage.value,
                maxPercentage = maxPercentage,
                showPercentageSymbol = showPercentageSymbol
            ),
            style = centerTextStyle,
        )
    }
}

@Preview
@Composable
private fun CirclePercentagePreview() {
    CirclePercentage(
        currentPercentage = 50F,
        maxPercentage = 100F,
        centerTextStyle = TextStyle(
            color = Color.Black,
            textAlign = TextAlign.Center
        )
    )
}