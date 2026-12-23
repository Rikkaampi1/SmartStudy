package com.example.smartstudy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartstudy.core.database.SmartStudyDatabase
import com.example.smartstudy.data.repository.RoomTaskRepository
import com.example.smartstudy.feature.today.TodayViewModel
import com.example.smartstudy.feature.today.TodayViewModelFactory
import com.example.smartstudy.navigation.SmartStudyApp
import com.example.smartstudy.ui.theme.SmartStudyTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = SmartStudyDatabase.getInstance(
            applicationContext
        )

        val repository = RoomTaskRepository(
            database.taskDao()
        )

        val factory = TodayViewModelFactory(repository)

        setContent {
            SmartStudyTheme {
                val todayViewModel: TodayViewModel =
                    viewModel(factory = factory)

                SmartStudyApp(
                    todayViewModel = todayViewModel
                )
            }
        }
    }
}