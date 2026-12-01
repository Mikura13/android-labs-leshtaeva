package com.example.lab9

import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val textView = findViewById<TextView>(R.id.textView)
        textView.setOnLongClickListener { view ->
            Log.d("MenuDebug", "TEXTVIEW long click works")
            showContextMenuAsPopup(view)
            true
        }

        val btnPopup = findViewById<Button>(R.id.btnPopup)
        btnPopup.setOnClickListener { view ->
            showPopupMenu(view)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        Log.d("MenuDebug", "onCreateOptionsMenu called")
        menuInflater.inflate(R.menu.options_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_about -> {
                AlertDialog.Builder(this)
                    .setTitle("О программе")
                    .setMessage("Лабораторная работа 9.\nЛештаева С.В.")
                    .setPositiveButton("OK", null)
                    .show()
                true
            }
            R.id.action_settings -> {
                Toast.makeText(this, "Настройки", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.action_exit -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    private fun showContextMenuAsPopup(view: View) {
        val popup = PopupMenu(this, view)
        popup.menuInflater.inflate(R.menu.context_menu, popup.menu)
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.context_copy -> {
                    Toast.makeText(this, "Копировать", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.context_share -> {
                    Toast.makeText(this, "Поделиться", Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun showPopupMenu(view: View) {
        val popup = PopupMenu(this, view)
        popup.menuInflater.inflate(R.menu.popup_menu, popup.menu)

        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.popup_edit -> {
                    Toast.makeText(this, "Редактировать", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.popup_delete -> {
                    Toast.makeText(this, "Удалить", Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }
        popup.show()
    }
}