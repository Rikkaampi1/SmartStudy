package com.example.smartstudy.feature.today.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun DurationPicker(
    estimatedMinutes: Int?,
    onDurationChanged: (Int?) -> Unit,
    modifier: Modifier = Modifier,
    onValidityChanged: (Boolean) -> Unit = {},
    enabled: Boolean = true
) {
    var isManual by rememberSaveable {
        mutableStateOf(estimatedMinutes != null)
    }

    var hours by rememberSaveable {
        mutableStateOf(
            ((estimatedMinutes ?: 60) / 60).toString()
        )
    }

    var minutes by rememberSaveable {
        mutableStateOf(
            ((estimatedMinutes ?: 60) % 60).toString()
                .padStart(2, '0')
        )
    }

    val hoursValue = hours.toIntOrNull()
    val minutesValue = minutes.toIntOrNull()

    val isValid = hoursValue != null &&
            hoursValue in 0..10000 &&
            minutesValue != null &&
            minutesValue in 0..59 &&
            hoursValue * 60 + minutesValue > 0

    fun publishDuration(
        manual: Boolean,
        hoursText: String,
        minutesText: String
    ) {
        if (!manual) {
            onDurationChanged(null)
            onValidityChanged(true)
            return
        }

        val h = hoursText.toIntOrNull()
        val m = minutesText.toIntOrNull()

        if (
            h == null ||
            h !in 0..10000 ||
            m == null ||
            m !in 0..59 ||
            h * 60 + m <= 0
        ) {
            onValidityChanged(false)
            return
        }

        onDurationChanged(h * 60 + m)
        onValidityChanged(true)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Продолжительность",
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = !isManual,
                onClick = {
                    isManual = false
                    publishDuration(false, hours, minutes)
                },
                enabled = enabled
            )
            Text("Пока не знаю")
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = isManual,
                onClick = {
                    isManual = true
                    publishDuration(true, hours, minutes)
                },
                enabled = enabled
            )
            Text("Указать самостоятельно")
        }

        if (isManual) {
            OutlinedCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = hours,
                            onValueChange = { value ->
                                if (
                                    value.length <= 5 &&
                                    value.all { it in '0'..'9' }
                                ) {
                                    hours = value
                                    publishDuration(isManual, value, minutes)
                                }
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("Часы") },
                            singleLine = true,
                            enabled = enabled,
                            isError = hoursValue == null ||
                                    hoursValue !in 0..10000,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            ),
                            textStyle =
                                MaterialTheme.typography.headlineSmall
                        )

                        Text(
                            text = ":",
                            style =
                                MaterialTheme.typography.headlineMedium
                        )

                        OutlinedTextField(
                            value = minutes,
                            onValueChange = { value ->
                                if (
                                    value.length <= 2 &&
                                    value.all { it in '0'..'9' }
                                ) {
                                    minutes = value
                                    publishDuration(isManual, hours, value)
                                }
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("Минуты") },
                            singleLine = true,
                            enabled = enabled,
                            isError = minutesValue == null ||
                                    minutesValue !in 0..59,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            ),
                            textStyle =
                                MaterialTheme.typography.headlineSmall
                        )
                    }

                    if (!isValid) {
                        Text(
                            text = "Укажи корректную продолжительность",
                            color = MaterialTheme.colorScheme.error,
                            style =
                                MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        } else {
            Text(
                text = "Продолжительность можно определить позже",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(
    showBackground = true,
    name = "Manual duration"
)
@Composable
private fun ManualDurationPreview() {
    MaterialTheme {
        Surface {
            DurationPicker(
                estimatedMinutes = 150,
                onDurationChanged = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(
    showBackground = true,
    name = "Unknown duration"
)
@Composable
private fun UnknownDurationPreview() {
    MaterialTheme {
        Surface {
            DurationPicker(
                estimatedMinutes = null,
                onDurationChanged = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}