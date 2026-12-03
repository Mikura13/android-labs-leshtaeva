package com.example.lab6

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import android.view.animation.AnimationUtils

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val textView = findViewById<TextView>(R.id.textView)
        val button = findViewById<Button>(R.id.button)

        button.setOnClickListener {
            // Загружаем XML-анимацию из res/anim/anim.xml
            val animation = AnimationUtils.loadAnimation(this, R.anim.tween_anim)
            // Применяем к TextView
            textView.startAnimation(animation)
        }
    }
}