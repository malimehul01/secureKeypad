package com.mehul.securekeypad.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun KeypadRow(
    first: String,
    second: String,
    third: String,
    onDigitClick: (String) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (first.isEmpty()) {
            Spacer(
                modifier = Modifier.size(width = 100.dp, height = 72.dp)
            )
        } else {
            KeypadButton(label = first, onClick = { onDigitClick(it) })
        }
        KeypadButton(label = second, onClick = { onDigitClick(it) })
        KeypadButton(label = third, onClick = { onDigitClick(it) })
    }
}

@Composable
fun KeypadButton(
    label: String,
    onClick: (String) -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .size(width = 100.dp, height = 72.dp)
            .clip(shape)
            .background(color = MaterialTheme.colorScheme.primary, shape = shape)
            .clickable { onClick(label) },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 24.sp,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}
