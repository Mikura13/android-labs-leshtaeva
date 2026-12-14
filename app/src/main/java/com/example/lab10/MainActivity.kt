package com.example.lab10

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import android.view.Menu
import android.view.MenuItem

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Простой диалог
        findViewById<Button>(R.id.btnSimpleDialog).setOnClickListener {
            showSimpleDialog()
        }

        // 2. Диалог с кнопками
        findViewById<Button>(R.id.btnDialogWithButtons).setOnClickListener {
            showDialogWithButtons()
        }

        // 3. Диалог со списком
        findViewById<Button>(R.id.btnDialogWithList).setOnClickListener {
            showDialogWithList()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.options_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_about -> {
                showAboutDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    private fun showSimpleDialog() {
        AlertDialog.Builder(this)
            .setTitle("Простой диалог")
            .setMessage("Это сообщение в диалоговом окне.")
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }
    private fun showDialogWithButtons() {
        AlertDialog.Builder(this)
            .setTitle("Подтверждение")
            .setMessage("Вы уверены, что хотите выполнить это действие?")
            .setPositiveButton("Да") { dialog, _ ->
                Toast.makeText(this, "Выбрано: Да", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Нет") { dialog, _ ->
                Toast.makeText(this, "Выбрано: Нет", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNeutralButton("Позже") { dialog, _ ->
                Toast.makeText(this, "Выбрано: Позже", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .show()
    }
    private fun showDialogWithList() {
        val items = arrayOf("Пункт 1", "Пункт 2", "Пункт 3", "Пункт 4")

        AlertDialog.Builder(this)
            .setTitle("Выберите пункт")
            .setItems(items) { dialog, which ->
                Toast.makeText(this, "Выбран: ${items[which]}", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Отмена") { dialog, _ -> dialog.dismiss() }
            .show()
    }
    private fun showAboutDialog() {
        AlertDialog.Builder(this)
            .setTitle("О программе")
            .setMessage(
                "Лабораторная работа 10\n\n" +
                        "Автор: Лештаева Софья Валентиновна\n" +
                        "Группа: БОМ41ПРИ"
            )
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}