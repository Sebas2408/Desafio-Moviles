package com.example.desafiopractico2.model

data class Task(
    var id: String = "",
    var title: String = "",
    var description: String = "",
    var completed: Boolean = false,
    var createdAt: Long = System.currentTimeMillis()
)