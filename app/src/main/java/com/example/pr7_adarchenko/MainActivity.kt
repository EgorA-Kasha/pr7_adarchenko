package com.example.pr7_adarchenko

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pr7_adarchenko.databinding.ActivityMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var repo: NotesRepository
    private lateinit var adapter: NotesAdapter
    private var query = ""
    private var sortByDate = true
    private var searchJob: Job? = null

    private val editorLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { refresh() }

    override fun onCreate(savedInstanceState: Bundle?) {
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        val dark = prefs.getBoolean("dark", false)
        AppCompatDelegate.setDefaultNightMode(
            if (dark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        repo = NotesRepository(this)
        sortByDate = prefs.getBoolean("sortDate", true)

        adapter = NotesAdapter(
            onClick = { note -> editorLauncher.launch(NoteEditorActivity.newIntent(this, note.id)) },
            onLongClick = { note -> showActions(note) }
        )
        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter

        binding.searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                searchJob?.cancel()
                searchJob = lifecycleScope.launch {
                    delay(400)
                    query = s?.toString()?.trim() ?: ""
                    refresh()
                }
            }
        })

        binding.fab.setOnClickListener {
            editorLauncher.launch(Intent(this, NoteEditorActivity::class.java))
        }
        binding.settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        refresh()
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        var list = repo.getAll()
        if (query.isNotEmpty()) list = list.filter { it.title.contains(query, true) }.toMutableList()
        list = if (sortByDate) list.sortedByDescending { it.updatedAt }.toMutableList()
        else list.sortedBy { it.title }.toMutableList()
        list = list.sortedByDescending { it.pinned }.toMutableList()
        adapter.submit(list)
    }

    private fun showActions(note: Note) {
        val pinText = if (note.pinned) "Открепить" else "Закрепить"
        MaterialAlertDialogBuilder(this)
            .setItems(arrayOf(pinText, "Удалить")) { _, which ->
                when (which) {
                    0 -> {
                        note.pinned = !note.pinned
                        note.updatedAt = System.currentTimeMillis()
                        repo.upsert(note)
                        refresh()
                    }
                    1 -> {
                        repo.delete(note.id)
                        refresh()
                    }
                }
            }
            .show()
    }
}