package com.example.mynotes.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mynotes.R
import com.example.mynotes.data.Note
import com.example.mynotes.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val vm: NoteViewModel by viewModels()
    private lateinit var adapter: NoteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        adapter = NoteAdapter(
            onClick = { note -> showAddEditDialog(note) },
            onLongClick = { note -> confirmDelete(note) }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        vm.notes.observe(this) { list ->
            adapter.submitList(list)
        }

        binding.fabAdd.setOnClickListener { showAddEditDialog() }
    }

    private fun showAddEditDialog(note: Note? = null) {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_add_edit_note, null, false)
        val etTitle = view.findViewById<EditText>(R.id.etTitle)
        val etContent = view.findViewById<EditText>(R.id.etContent)

        if (note != null) {
            etTitle.setText(note.title)
            etContent.setText(note.content)
        }

        AlertDialog.Builder(this)
            .setTitle(if (note == null) "Add Note" else "Edit Note")
            .setView(view)
            .setPositiveButton(if (note == null) "Save" else "Update") { d, _ ->
                val title = etTitle.text.toString().trim()
                val content = etContent.text.toString().trim()
                if (title.isEmpty()) {
                    Toast.makeText(this, "Title can't be empty ✗", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (note == null) {
                    vm.add(title, content) { ok ->
                        runOnUiThread {
                            Toast.makeText(this, if (ok) "Note saved ✓" else "Failed to save ✗", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    vm.update(
                        note.copy(
                            title = title,
                            content = content,
                            timestamp = System.currentTimeMillis()
                        )
                    ) { ok ->
                        runOnUiThread {
                            Toast.makeText(this, if (ok) "Note updated ✓" else "Failed to update ✗", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                d.dismiss()
            }
            .setNegativeButton("Cancel") { d, _ ->
                Toast.makeText(this, "Cancelled ✗", Toast.LENGTH_SHORT).show()
                d.dismiss()
            }
            .show()
    }

    private fun confirmDelete(note: Note) {
        AlertDialog.Builder(this)
            .setTitle("Delete note?")
            .setMessage("This action cannot be undone.")
            .setPositiveButton("Delete") { d, _ ->
                vm.delete(note) { ok ->
                    runOnUiThread {
                        Toast.makeText(this, if (ok) "Note deleted ✓" else "Delete failed ✗", Toast.LENGTH_SHORT).show()
                    }
                }
                d.dismiss()
            }
            .setNegativeButton("Cancel") { d, _ ->
                Toast.makeText(this, "Delete cancelled ✗", Toast.LENGTH_SHORT).show()
                d.dismiss()
            }
            .show()
    }
}
