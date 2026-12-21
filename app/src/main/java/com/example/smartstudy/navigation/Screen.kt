package com.example.smartstudy.navigation

enum class Screen(
    val title: String,
    val symbol: String
) {
    TODAY("Сегодня", "◷"),
    PROJECTS("Проекты", "▤"),
    ASSISTANT("ИИ", "✦"),
    ANALYTICS("Аналитика", "▥")
}