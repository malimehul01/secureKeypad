package com.mehul.securekeypad.presentation.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mehul.securekeypad.data.LocalDataSource.PinSecurityManager

import com.mehul.securekeypad.presentation.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun ConfirmPinScreen(
    onNextClick: () -> Unit,
    viewModel: MainViewModel,
    pinManager: PinSecurityManager
) {
    val context = LocalContext.current
    var confirmPin by rememberSaveable { mutableStateOf("") }
    var isConfirming by rememberSaveable { mutableStateOf(false) }
    val scope= rememberCoroutineScope()
    val digits = rememberSaveable { ArrayList((0..9).map { it.toString() }.shuffled()) }

    fun onDigitClick(value: String) {
        if (!isConfirming&&confirmPin.length < 4) {
            confirmPin += value
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                space = 40.dp,
                alignment = Alignment.CenterVertically
            ),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = Icons.Outlined.VerifiedUser,
                contentDescription = "shield icon",
                tint = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(8.dp)
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Confirm PIN",
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "Confirm your 4-digit PIN",
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                repeat(4) { index ->
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.onPrimary,
                                RoundedCornerShape(15.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (index < confirmPin.length) {
                            Text(
                                text = "●",
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.onSecondary
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .padding(bottom = 24.dp)
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(
                space = 25.dp,
                alignment = Alignment.CenterVertically
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            KeypadRow(digits[0], digits[1], digits[2], onDigitClick = { onDigitClick(it) })
            KeypadRow(digits[3], digits[4], digits[5], onDigitClick = { onDigitClick(it) })
            KeypadRow(digits[6], digits[7], digits[8], onDigitClick = { onDigitClick(it) })
            KeypadRow("X", digits[9], "➡", onDigitClick = {
                if(isConfirming)return@KeypadRow
                when (it) {
                    "X" -> {
                        if (confirmPin.isNotEmpty()) {
                            confirmPin = confirmPin.dropLast(1)
                        }
                    }
                    "➡" -> {
                        if (confirmPin.length != 4) {
                            Toast.makeText(context, "Please Enter a 4-digit PIN", Toast.LENGTH_SHORT).show()
                        } else {
                            val createPin = viewModel.createPin.value
                            if (confirmPin == createPin) {
                                isConfirming = true
                                scope.launch {
                                    try {
                                        pinManager.savePin(confirmPin)
                                        onNextClick()
                                    } finally {
                                        isConfirming = false
                                    }
                                }
                            } else {
                                confirmPin = ""
                                isConfirming = false
                                Toast.makeText(context, "PINs do not match. Please try again.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    else -> {
                        onDigitClick(it)
                    }
                }
            })
        }
    }
}
