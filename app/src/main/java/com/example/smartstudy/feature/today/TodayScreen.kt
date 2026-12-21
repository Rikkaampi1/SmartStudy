package com.example.smartstudy.feature.today

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.example.smartstudy.ui.theme.SmartSpacing

@Composable
fun TodayScreen(
    state: TodayUiState,
    onTaskChecked: (String, Boolean) -> Unit
) {
    val date = LocalDate.now().format(
        DateTimeFormatter.ofPattern(
            "d MMMM, EEEE",
            Locale.forLanguageTag("ru")
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = SmartSpacing.ExtraLarge),
        verticalArrangement = Arrangement.spacedBy(SmartSpacing.Large),
        contentPadding = PaddingValues(vertical = SmartSpacing.Large)
    ) {
        item {
            Text(
                text = date,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Твой учебный день",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Сосредоточься на главном.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(SmartSpacing.ExtraLarge),
                    verticalArrangement = Arrangement.spacedBy(SmartSpacing.Medium)
                ) {
                    Text("ПРОГРЕСС ДНЯ")

                    Text(
                        text = "${state.progressPercent}%",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )

                    LinearProgressIndicator(
                        progress = { state.progress },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        "${state.completedCount} из " +
                                "${state.totalCount} задач выполнено"
                    )
                }
            }
        }

        item {
            Text(
                text = "План на сегодня",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        }

        items(
            items = state.tasks,
            key = { it.id }
        ) { task ->
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(SmartSpacing.Medium),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = task.title,
                            fontWeight = FontWeight.Medium,
                            textDecoration = if (task.completed) {
                                TextDecoration.LineThrough
                            } else {
                                TextDecoration.None
                            }
                        )

                        Text(
                            text = task.time,
                            color = MaterialTheme
                                .colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Checkbox(
                        checked = task.completed,
                        onCheckedChange = { checked ->
                            onTaskChecked(task.id, checked)
                        }
                    )
                }
            }
        }

        item {
            Text(
                text = "Демонстрационное расписание",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}