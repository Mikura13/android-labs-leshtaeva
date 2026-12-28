package com.example.lab_12

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var mediaPlayer: MediaPlayer
    private lateinit var tvStatus: TextView
    private lateinit var audioManager: AudioManager
    private var audioFocusRequest: AudioFocusRequest? = null

    // Слушатель изменения аудиофокуса
    private val audioFocusListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        when (focusChange) {
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                // Другое приложение забрало фокус — ставим на паузу
                if (mediaPlayer.isPlaying) {
                    mediaPlayer.pause()
                    tvStatus.text = "Пауза (фокус потерян)"
                }
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                // Можно приглушить звук, но не обязательно
                mediaPlayer.setVolume(0.2f, 0.2f)
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                // Фокус вернулся — восстанавливаем громкость
                mediaPlayer.setVolume(1f, 1f)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager

        mediaPlayer = MediaPlayer.create(this, R.raw.depths_of_desire)

        findViewById<Button>(R.id.btnPlay).setOnClickListener {
            if (requestAudioFocus()) {
                if (!mediaPlayer.isPlaying) {
                    mediaPlayer.start()
                    tvStatus.text = "Воспроизведение..."
                }
            } else {
                tvStatus.text = "Не удалось получить аудиофокус"
            }
        }

        findViewById<Button>(R.id.btnPause).setOnClickListener {
            if (mediaPlayer.isPlaying) {
                mediaPlayer.pause()
                tvStatus.text = "Пауза"
            }
        }

        findViewById<Button>(R.id.btnStop).setOnClickListener {
            if (mediaPlayer.isPlaying || mediaPlayer.currentPosition > 0) {
                mediaPlayer.stop()
                mediaPlayer.prepare()
                mediaPlayer.seekTo(0)
                tvStatus.text = "Остановлено"
            }
            abandonAudioFocus()
        }

        mediaPlayer.setOnCompletionListener {
            tvStatus.text = "Воспроизведение завершено"
            abandonAudioFocus()
        }
    }

    // ================= АУДИОФОКУС =================

    private fun requestAudioFocus(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()

            audioFocusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(attributes)
                .setAcceptsDelayedFocusGain(false)
                .setOnAudioFocusChangeListener(audioFocusListener)
                .build()

            val result = audioManager.requestAudioFocus(audioFocusRequest!!)
            result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        } else {
            @Suppress("DEPRECATION")
            val result = audioManager.requestAudioFocus(
                audioFocusListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
            )
            result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        }
    }

    private fun abandonAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        } else {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus(audioFocusListener)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        abandonAudioFocus()
        mediaPlayer.release()
    }
}