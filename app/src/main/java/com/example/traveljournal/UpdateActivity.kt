package com.example.traveljournal

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class UpdateActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    private var trvlldID: Int = -1

    private lateinit var editLocationName: EditText
    private lateinit var editNote: EditText
    private lateinit var saveButton: Button


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_update)

        dbHelper = DatabaseHelper(this)

        trvlldID = intent.getIntExtra("trvlldID", -1)
        if (trvlldID == -1) {
            finish()
            return
        }

        val travelled = dbHelper.getTravelledByTrvlldID(trvlldID)

        editLocationName = findViewById(R.id.editLocationName)
        editNote = findViewById(R.id.editNote)
        saveButton = findViewById(R.id.saveButton)

        editNote.setText(travelled?.note ?: "")
        editLocationName.setText(travelled?.locationName ?: "")

        saveButton.setOnClickListener {
            travelled?.let {
                val newLocationName = editLocationName.text.toString()
                val newNote = editNote.text.toString()
                val updateTravelled = Travelled(trvlldID, newLocationName, newNote)
                dbHelper.updateTravelled(updateTravelled)
                finish()
                Toast.makeText(this, "Saved Changes", Toast.LENGTH_SHORT).show()
            }
        }
    }
}