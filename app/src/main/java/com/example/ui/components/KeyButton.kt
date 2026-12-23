package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalZakhrafaPalette
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun KeyButton(
    label: String,
    modifier: Modifier = Modifier,
    isSpecial: Boolean = false,
    isHighlighted: Boolean = false,
    fontSize: TextUnit = 18.sp,
    height: Dp = 48.dp,
    soundEnabled: Boolean = true,
    hapticEnabled: Boolean = true,
    testTag: String? = null,
    onFeedback: (view: android.view.View?, isSpecial: Boolean) -> Unit,
    onClick: () -> Unit
) {
    val palette = LocalZakhrafaPalette.current
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 900f),
        label = "key_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            isHighlighted && isPressed -> palette.primary.copy(alpha = 0.85f)
            isHighlighted -> palette.primaryContainer
            isPressed -> palette.primary.copy(alpha = 0.24f)
            isSpecial -> palette.keyCapSpecial
            else -> palette.keyCap
        },
        label = "key_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isPressed || isHighlighted -> palette.primary.copy(alpha = 0.7f)
            else -> palette.border.copy(alpha = 0.6f)
        },
        label = "key_border"
    )
    val textColor = when {
        isHighlighted && isPressed -> palette.onPrimary
        isHighlighted -> palette.primary
        else -> TextPrimary
    }

    Surface(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .height(height)
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    onFeedback(view, isSpecial)
                    onClick()
                }
            ),
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(
            width = if (isPressed || isHighlighted) 1.dp else 0.7.dp,
            color = borderColor
        ),
        shadowElevation = if (isPressed) 0.dp else 2.5.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isPressed) 0.09f else 0.045f),
                            Color.Black.copy(alpha = if (isPressed) 0.0f else 0.08f)
                        )
                    )
                )
                .padding(horizontal = 1.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontFamily = CairoFontFamily,
                fontWeight = if (isSpecial) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = fontSize,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
        }
    }
}

@Composable
fun RepeatKeyButton(
    modifier: Modifier = Modifier,
    height: Dp = 48.dp,
    testTag: String? = null,
    onFeedback: (view: android.view.View?, isSpecial: Boolean) -> Unit,
    onTrigger: () -> Unit,
    content: @Composable () -> Unit
) {
    val palette = LocalZakhrafaPalette.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    var pressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 900f),
        label = "repeat_key_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (pressed) palette.primary.copy(alpha = 0.25f) else palette.keyCapSpecial,
        label = "repeat_key_bg"
    )

    Surface(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .defaultMinSize(minWidth = 48.dp, minHeight = height)
            .height(height)
            .scale(scale)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        onFeedback(view, true)
                        onTrigger()
                        val job = scope.launch {
                            delay(420L)
                            while (pressed) {
                                onTrigger()
                                delay(60L)
                            }
                        }
                        try {
                            tryAwaitRelease()
                        } finally {
                            pressed = false
                            job.cancel()
                        }
                    }
                )
            },
        shape = RoundedCornerShape(9.dp),
        color = bgColor,
        border = BorderStroke(
            width = if (pressed) 1.dp else 0.7.dp,
            color = if (pressed) palette.primary.copy(alpha = 0.7f) else palette.border.copy(alpha = 0.6f)
        ),
        shadowElevation = if (pressed) 0.dp else 2.dp
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}
