package com.example.smartstudy.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartstudy.feature.common.PlaceholderScreen
import com.example.smartstudy.feature.today.TodayScreen
import com.example.smartstudy.feature.today.TodayViewModel
import com.example.smartstudy.feature.today.components.TaskEditorDialog
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartStudyApp(
    todayViewModel: TodayViewModel
) {
    var selectedScreen by rememberSaveable {
        mutableStateOf(Screen.TODAY)
    }

    val todayState by todayViewModel.uiState
        .collectAsStateWithLifecycle()

    val editorState by todayViewModel.editorState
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
                    onTaskChecked = todayViewModel::setTaskCompleted,
                    onCreateTask = todayViewModel::openCreateTaskEditor,
                    onEditTask = todayViewModel::openEditTaskEditor,
                    onTaskDeleted = todayViewModel::deleteTask,
                    onErrorDismissed = todayViewModel::clearError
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

    editorState?.let { editor ->
        TaskEditorDialog(
            initialState = editor.initialState,
            isSaving = editor.isSaving,
            errorMessage = editor.errorMessage,
            onDismiss = todayViewModel::dismissTaskEditor,
            onSave = todayViewModel::saveTask
        )
    }
}