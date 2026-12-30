package com.mehul.securekeypad.presentation.screens

import android.os.SystemClock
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
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.mehul.securekeypad.data.LocalDataSource.PinSecurityManager
import com.mehul.securekeypad.data.LocalDataSource.SharedPrefs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.max

@Composable
fun PinScreen(
    onNextClick: () -> Unit,
    pinManager: PinSecurityManager
) {
    val context = LocalContext.current

    var finalPin by rememberSaveable { mutableStateOf("") }
    var incorrectAttempts by rememberSaveable { mutableIntStateOf(0) }
    var remainingSeconds by rememberSaveable { mutableIntStateOf(0) }
    var isTimerRunning by rememberSaveable { mutableStateOf(false) }
    var isVerifying by rememberSaveable {mutableStateOf(false)}
    val scope= rememberCoroutineScope()
    val digits = rememberSaveable { ArrayList((0..9).map { it.toString() }.shuffled()) }

    LifecycleResumeEffect(Unit) {
        val lockoutEndTime = SharedPrefs.getLockoutEndTime(context)
        incorrectAttempts= SharedPrefs.getIncorrectAttempts(context)
        if (lockoutEndTime > 0) {
            val now = System.currentTimeMillis()
            val diffSeconds = max(0, ((lockoutEndTime - now) / 1000).toInt())
            if (diffSeconds > 0) {
                remainingSeconds = diffSeconds
                isTimerRunning = true
            }else{
                SharedPrefs.clearLockout(context)
                SharedPrefs.setIncorrectAttempts(context,0)
                isTimerRunning = false
            }
        }
        onPauseOrDispose {

        }
    }

    // Countdown loop
    LaunchedEffect(isTimerRunning) {
        if (isTimerRunning) {
            while (remainingSeconds > 0) {
                delay(1000)
                val lockoutEndTime = SharedPrefs.getLockoutEndTime(context)
                val now = System.currentTimeMillis()
                val actualRemaining = max(0, ((lockoutEndTime - now) / 1000).toInt())
                remainingSeconds = actualRemaining
            }
            isTimerRunning = false
            incorrectAttempts = 0
            SharedPrefs.setIncorrectAttempts(context,incorrectAttempts)
            SharedPrefs.clearLockout(context)
        }
    }

    fun onDigitClick(value: String) {
        if (!isTimerRunning &&!isVerifying && finalPin.length < 4) {
            finalPin += value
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
                imageVector = if (isTimerRunning) Icons.Outlined.Timer else Icons.Outlined.Lock,
                contentDescription = "screen icon",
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
                    text = if (isTimerRunning) "Too Many Attempts" else "Enter PIN",
                    color = MaterialTheme.colorScheme.secondary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isTimerRunning) "App is temporarily locked" else "Enter your 4-digit PIN",
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }


            if (isTimerRunning) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primary)
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.onSecondary,
                            RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val formattedTime = remember(remainingSeconds) {
                        String.format(Locale.ROOT, "%02d:%02d", remainingSeconds / 60, remainingSeconds % 60)
                    }
                    Text(
                        text = "Try again in $formattedTime",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }
            } else {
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
                            if (index < finalPin.length) {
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
        }

        Column(
            modifier = Modifier
                .padding(bottom = 24.dp)
                .weight(1f)
                .alpha(if (isTimerRunning) 0.4f else 1f),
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
                if(isVerifying)return@KeypadRow
                if (isTimerRunning) return@KeypadRow
                when (it) {
                    "X" -> {
                        if (finalPin.isNotEmpty()) {
                            finalPin = finalPin.dropLast(1)
                        }
                    }
                    "➡" -> {
                        if (finalPin.length != 4) {
                            Toast.makeText(context, "Please Enter a 4-digit PIN", Toast.LENGTH_SHORT).show()
                        } else {
                            scope.launch {
                                isVerifying = true
                                try {
                                    if (pinManager.verifyPin(finalPin)) {
                                        incorrectAttempts=0
                                        SharedPrefs.setIncorrectAttempts(context,incorrectAttempts)
                                        onNextClick()

                                    } else {
                                        incorrectAttempts++
                                        SharedPrefs.setIncorrectAttempts(context, incorrectAttempts)
                                        finalPin = ""
                                        if (incorrectAttempts >= 3) {
                                            val lockoutEndTime = System.currentTimeMillis() + 30_000L
                                            SharedPrefs.saveLockoutEndTime(context, lockoutEndTime)
                                            remainingSeconds = 30
                                            isTimerRunning = true
                                        } else {
                                            Toast.makeText(
                                                context,
                                                "Incorrect PIN. Attempts left: ${3 - incorrectAttempts}",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                } finally {
                                    isVerifying = false
                                }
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
