package com.example.amrullah_note

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

// Data class Note harus didefinisikan di sini
data class Note(
    val id: Int,
    val title: String,
    val content: String,
    val date: String
)

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var btnAdd: Button
    private lateinit var noteAdapter: NoteAdapter
    private val noteList = mutableListOf<Note>()
    private var currentId = 1

    // Menggunakan Activity Result API yang baru (tidak deprecated)
    private val addNoteLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            val data = result.data!!
            val title = data.getStringExtra("TITLE") ?: ""
            val content = data.getStringExtra("CONTENT") ?: ""
            val isEditMode = data.getBooleanExtra("EDIT_MODE", false)

            if (isEditMode) {
                val noteId = data.getIntExtra("NOTE_ID", -1)
                if (noteId != -1) {
                    // Update catatan yang ada
                    val index = noteList.indexOfFirst { it.id == noteId }
                    if (index != -1) {
                        noteList[index] = Note(noteId, title, content, getCurrentDate())
                        // Gunakan notifyItemChanged untuk lebih efisien
                        noteAdapter.notifyItemChanged(index)
                    }
                }
            } else {
                // Tambah catatan baru
                val newNote = Note(currentId, title, content, getCurrentDate())
                noteList.add(newNote)
                currentId++
                // Gunakan notifyItemInserted untuk lebih efisien
                noteAdapter.notifyItemInserted(noteList.size - 1)
            }
        }
    }

    private val editNoteLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            val data = result.data!!
            val title = data.getStringExtra("TITLE") ?: ""
            val content = data.getStringExtra("CONTENT") ?: ""
            val noteId = data.getIntExtra("NOTE_ID", -1)

            if (noteId != -1) {
                val index = noteList.indexOfFirst { it.id == noteId }
                if (index != -1) {
                    noteList[index] = Note(noteId, title, content, getCurrentDate())
                    noteAdapter.notifyItemChanged(index)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        btnAdd = findViewById(R.id.btnAdd)

        setupRecyclerView()
        loadSampleNotes()

        btnAdd.setOnClickListener {
            val intent = Intent(this, AddNoteActivity::class.java)
            addNoteLauncher.launch(intent)
        }
    }

    private fun setupRecyclerView() {
        noteAdapter = NoteAdapter(noteList) { note ->
            // Klik untuk edit catatan
            val intent = Intent(this, AddNoteActivity::class.java)
            intent.putExtra("EDIT_MODE", true)
            intent.putExtra("NOTE_ID", note.id)
            intent.putExtra("TITLE", note.title)
            intent.putExtra("CONTENT", note.content)
            editNoteLauncher.launch(intent)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = noteAdapter
    }

    private fun loadSampleNotes() {
        // Hapus dulu semua data
        noteList.clear()

        // Tambah catatan contoh
        noteList.add(Note(1, "Belanja", "Beli susu, telur, dan roti", getCurrentDate()))
        noteList.add(Note(2, "Meeting", "Meeting dengan tim jam 10:00", getCurrentDate()))
        noteList.add(Note(3, "Ide Project", "Buat aplikasi catatan sederhana", getCurrentDate()))

        // Notifikasi adapter dengan cara yang efisien
        noteAdapter.notifyDataSetChanged()
    }

    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date())
    }
}