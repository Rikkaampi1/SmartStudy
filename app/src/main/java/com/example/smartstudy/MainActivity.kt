package com.example.smartstudy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartstudy.feature.today.TodayScreen
import com.example.smartstudy.feature.today.TodayViewModel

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
            MaterialTheme(
                colorScheme = SmartStudyColors
            ) {
                SmartStudyApp()
            }
        }
    }
}

enum class Screen(
    val title: String,
    val symbol: String
) {
    TODAY("Сегодня", "◷"),
    PROJECTS("Проекты", "▤"),
    ASSISTANT("ИИ", "✦"),
    ANALYTICS("Аналитика", "▥")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartStudyApp(
    todayViewModel: TodayViewModel = viewModel()
) {
    var selectedScreen by rememberSaveable {
        mutableStateOf(Screen.TODAY)
    }

    val todayState by todayViewModel.uiState
        .collectAsStateWithLifecycle()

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
                Screen.entries.forEach { screen ->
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
                    state = todayState,
                    onTaskChecked =
                        todayViewModel::setTaskCompleted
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