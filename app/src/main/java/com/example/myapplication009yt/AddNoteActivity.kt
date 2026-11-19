package com.example.myapplication009yt

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myapplication009yt.data.Note
import com.example.myapplication009yt.data.NoteHubDatabaseInstance
import com.example.myapplication009yt.databinding.ActivityAddNoteBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import android.R as AndroidR

class AddNoteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddNoteBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityAddNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val noteId = intent.getIntExtra("NOTE_ID", -1)
        if (noteId != -1) {
            binding.editTextTitle.setText(intent.getStringExtra("NOTE_TITLE"))
            binding.editTextContent.setText(intent.getStringExtra("NOTE_CONTENT"))
        }

        val db = NoteHubDatabaseInstance.getDatabase(this)
        val noteDao = db.noteDao()

        binding.btnSaveNote.setOnClickListener {
            val title = binding.editTextTitle.text.toString()
            val content = binding.editTextContent.text.toString()

            if (title.isEmpty() || content.isEmpty()) {
                Toast.makeText(this, "Vyplň název i obsah", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            CoroutineScope(Dispatchers.IO).launch {
                if (noteId != -1) {
                    val updatedNote = Note(id = noteId, title = title, content = content)
                    noteDao.update(updatedNote)
                } else {
                    val newNote = Note(title = title, content = content)
                    noteDao.insert(newNote)
                }
                finish()
            }
        }
    }

    override fun finish() {
        super.finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(AndroidR.anim.fade_in, AndroidR.anim.fade_out)
    }
}
