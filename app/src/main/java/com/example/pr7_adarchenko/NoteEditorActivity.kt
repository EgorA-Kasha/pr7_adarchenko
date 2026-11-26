package com.example.pr7_adarchenko

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import com.example.pr7_adarchenko.databinding.ActivityNoteEditorBinding

class NoteEditorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNoteEditorBinding
    private lateinit var repo: NotesRepository
    private var note = Note()

    companion object {
        private const val EXTRA_ID = "id"
        fun newIntent(context: Context, id: Long) =
            Intent(context, NoteEditorActivity::class.java).putExtra(EXTRA_ID, id)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNoteEditorBinding.inflate(layoutInflater)
        setContentView(binding.root)
        repo = NotesRepository(this)

        val id = intent.getLongExtra(EXTRA_ID, -1L)
        if (id != -1L) repo.getById(id)?.let { note = it }

        binding.titleInput.setText(note.title)
        binding.contentInput.setText(note.content)
        updateCounter()

        binding.contentInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) { updateCounter() }
        })

        binding.saveButton.setOnClickListener {
            note.title = binding.titleInput.text.toString().trim()
            note.content = binding.contentInput.text.toString()
            note.updatedAt = System.currentTimeMillis()
            repo.upsert(note)
            setResult(RESULT_OK)
            finish()
        }

        binding.shareButton.setOnClickListener {
            val text = "${binding.titleInput.text}\n${binding.contentInput.text}"
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            startActivity(Intent.createChooser(send, "Поделиться"))
        }

        binding.deleteButton.setOnClickListener {
            if (id != -1L) repo.delete(id)
            setResult(RESULT_OK)
            finish()
        }
    }

    private fun updateCounter() {
        val len = binding.contentInput.text?.length ?: 0
        binding.counter.text = "$len / 500"
        binding.saveButton.isEnabled = len <= 500
    }
}