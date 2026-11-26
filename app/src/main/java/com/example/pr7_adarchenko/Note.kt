package com.example.pr7_adarchenko

data class Note(
    var id: Long = System.currentTimeMillis(),
    var title: String = "",
    var content: String = "",
    var pinned: Boolean = false,
    var updatedAt: Long = System.currentTimeMillis()
)