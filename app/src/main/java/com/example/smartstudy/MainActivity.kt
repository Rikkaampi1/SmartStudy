package com.example.smartstudy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val SmartStudyColors = darkColorScheme(
    primary = Color(0xFF818CF8),
    onPrimary = Color(0xFF101216),
    background = Color(0xFF101216),
    surface = Color(0xFF1C2027),
    onBackground = Color(0xFFF4F4F5),
    onSurface = Color(0xFFF4F4F5),
    onSurfaceVariant = Color(0xFFA1A1AA)
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(colorScheme = SmartStudyColors) {
                SmartStudyApp()
            }
        }
    }
}

enum class Screen(val title: String, val symbol: String) {
    TODAY("Сегодня", "◷"),
    PROJECTS("Проекты", "▤"),
    ASSISTANT("ИИ", "✦"),
    ANALYTICS("Аналитика", "▥")
}

data class StudyTask(
    val title: String,
    val time: String,
    val completed: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartStudyApp() {

    var selectedScreen by rememberSaveable {
        mutableStateOf(Screen.TODAY)
    }

    var tasks by remember {
        mutableStateOf(
            listOf(
                StudyTask(
                    "DevOps — анализ требований",
                    "12:00–13:30"
                ),
                StudyTask(
                    "Разработка SmartStudy",
                    "15:00–17:00"
                ),
                StudyTask(
                    "Изучение Kotlin",
                    "18:00–19:00"
                )
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "SmartStudy",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar {
                Screen.values().forEach { screen ->
                    NavigationBarItem(
                        selected = selectedScreen == screen,
                        onClick = {
                            selectedScreen = screen
                        },
                        icon = {
                            Text(screen.symbol)
                        },
                        label = {
                            Text(screen.title)
                        }
                    )
                }
            }
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedScreen) {

                Screen.TODAY -> TodayScreen(
                    tasks = tasks,
                    onTaskChecked = { index, checked ->
                        tasks = tasks.mapIndexed { i, task ->
                            if (i == index) {
                                task.copy(completed = checked)
                            } else {
                                task
                            }
                        }
                    }
                )

                Screen.PROJECTS -> PlaceholderScreen(
                    "Мои проекты",
                    "Здесь будут учебные проекты."
                )

                Screen.ASSISTANT -> PlaceholderScreen(
                    "ИИ-ассистент",
                    "Здесь будет интеллектуальное планирование."
                )

                Screen.ANALYTICS -> PlaceholderScreen(
                    "Аналитика",
                    "Здесь будет статистика учебной нагрузки."
                )
            }
        }
    }
}

@Composable
fun TodayScreen(
    tasks: List<StudyTask>,
    onTaskChecked: (Int, Boolean) -> Unit
) {

    val completedCount = tasks.count { it.completed }

    val progress = if (tasks.isEmpty()) {
        0f
    } else {
        completedCount.toFloat() / tasks.size
    }

    val date = LocalDate.now().format(
        DateTimeFormatter.ofPattern(
            "d MMMM, EEEE",
            Locale("ru")
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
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
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text("ПРОГРЕСС ДНЯ")

                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        "$completedCount из ${tasks.size} задач выполнено"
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

        itemsIndexed(tasks) { index, task ->

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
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
                            onTaskChecked(index, checked)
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

@Composable
fun PlaceholderScreen(
    title: String,
    description: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = description,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}