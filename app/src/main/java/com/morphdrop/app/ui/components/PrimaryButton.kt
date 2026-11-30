package com.morphdrop.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.tooling.preview.Preview
import com.morphdrop.app.ui.theme.MorphDropTheme
import com.morphdrop.app.ui.theme.isNeoBrutalist
import com.morphdrop.app.ui.utils.rememberHapticHelper
import com.morphdrop.app.ui.utils.rememberSoundHelper

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
) {
    val interactionSource = remember { MutableInteractionSource() }
    val haptic = rememberHapticHelper()
    val sound = rememberSoundHelper()
    // Press feedback: sink + shadow compress under Neo-Brutalist,
    // 0.97 scale under System (same shared helper as MorphButton).
    val pressAmount by rememberPressAmount(interactionSource, enabled)
    // Neo-Brutalist only: 12dp corners and a hard offset shadow when
    // enabled. Under the System style the button is the original pill
    // (CircleShape) with the soft 6dp elevation shadow.
    val brutalist = isNeoBrutalist
    val shape = if (brutalist) RoundedCornerShape(12.dp) else CircleShape
    val scheme = MaterialTheme.colorScheme

    // Hard offset shadow when enabled, flat when disabled. No border: the
    // fill is the scheme primary (ink in light, paper in dark), so an
    // outline-colored border would be invisible against it. The shadow
    // compresses 4dp → 2dp while pressed.
    val buttonModifier = modifier
        .then(
            if (brutalist) {
                if (enabled) Modifier.hardShadow(
                    shape,
                    offset = pressedShadowOffset(pressAmount),
                    color = MaterialTheme.brutalistShadowColor
                )
                else Modifier
            } else {
                Modifier.shadow(elevation = if (enabled) 6.dp else 0.dp, shape = shape)
            }
        )
        .clip(shape)
        .background(
            color = if (enabled) scheme.primary else scheme.surfaceVariant
        )
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = ripple(color = if (enabled) scheme.onPrimary else scheme.onSurfaceVariant),
            onClick = {
                haptic.click()
                sound.tick()
                onClick()
            }
        )
        .pressTransform(pressAmount, brutalist)
        .padding(contentPadding)

    Box(
        modifier = buttonModifier.defaultMinSize(minHeight = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (enabled) scheme.onPrimary else scheme.onSurfaceVariant,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF0F0F0)
@Composable
fun PrimaryButtonPreview() {
    MorphDropTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PrimaryButton(
                text = "Enabled Button",
                onClick = {},
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            PrimaryButton(
                text = "Disabled Button",
                enabled = false,
                onClick = {},
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
