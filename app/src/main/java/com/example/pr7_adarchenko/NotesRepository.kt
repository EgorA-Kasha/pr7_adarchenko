package com.example.pr7_adarchenko

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class NotesRepository(context: Context) {

    private val prefs = context.getSharedPreferences("notes", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val type = object : TypeToken<MutableList<Note>>() {}.type

    fun getAll(): MutableList<Note> {
        val json = prefs.getString("list", "[]") ?: "[]"
        return gson.fromJson(json, type) ?: mutableListOf()
    }

    fun getById(id: Long): Note? = getAll().firstOrNull { it.id == id }

    fun upsert(note: Note) {
        val list = getAll()
        val i = list.indexOfFirst { it.id == note.id }
        if (i >= 0) list[i] = note else list.add(note)
        prefs.edit().putString("list", gson.toJson(list)).apply()
    }

    fun delete(id: Long) {
        val list = getAll().filter { it.id != id }
        prefs.edit().putString("list", gson.toJson(list)).apply()
    }
}