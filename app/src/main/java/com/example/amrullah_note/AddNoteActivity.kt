package com.example.amrullah_note

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast

class AddNoteActivity : AppCompatActivity() {

    private lateinit var etTitle: EditText
    private lateinit var etContent: EditText
    private lateinit var btnSave: Button

    private var isEditMode = false
    private var noteId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_note)

        etTitle = findViewById(R.id.etTitle)
        etContent = findViewById(R.id.etContent)
        btnSave = findViewById(R.id.btnSave)

        // Cek apakah mode edit
        isEditMode = intent.getBooleanExtra("EDIT_MODE", false)

        if (isEditMode) {
            noteId = intent.getIntExtra("NOTE_ID", -1)
            val title = intent.getStringExtra("TITLE") ?: ""
            val content = intent.getStringExtra("CONTENT") ?: ""

            etTitle.setText(title)
            etContent.setText(content)
        }

        btnSave.setOnClickListener {
            saveNote()
        }
    }

    private fun saveNote() {
        val title = etTitle.text.toString().trim()
        val content = etContent.text.toString().trim()

        if (title.isEmpty()) {
            etTitle.error = "Judul tidak boleh kosong"
            return
        }

        if (content.isEmpty()) {
            etContent.error = "Isi catatan tidak boleh kosong"
            return
        }

        val resultIntent = Intent()
        resultIntent.putExtra("TITLE", title)
        resultIntent.putExtra("CONTENT", content)
        resultIntent.putExtra("EDIT_MODE", isEditMode)

        if (isEditMode) {
            resultIntent.putExtra("NOTE_ID", noteId)
        }

        setResult(RESULT_OK, resultIntent)
        finish()

        val message = if (isEditMode) "Catatan diperbarui" else "Catatan ditambahkan"
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}