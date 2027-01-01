package com.example.lab_12

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageButton
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var mediaPlayer: MediaPlayer
    private lateinit var tvTrackName: TextView
    private lateinit var tvTime: TextView
    private lateinit var seekBar: SeekBar
    private lateinit var audioManager: AudioManager
    private var audioFocusRequest: AudioFocusRequest? = null
    private var isUserSeeking = false

    private val handler = Handler(Looper.getMainLooper())
    private val updateTimeRunnable = object : Runnable {
        override fun run() {
            updateTimeDisplay()
            handler.postDelayed(this, 500)
        }
    }

    private val audioFocusListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        when (focusChange) {
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                if (mediaPlayer.isPlaying) {
                    mediaPlayer.pause()
                    tvTrackName.text = "Аудиодорожка: music (пауза)"
                    stopTimeUpdater()
                }
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                mediaPlayer.setVolume(0.2f, 0.2f)
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                mediaPlayer.setVolume(1f, 1f)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvTrackName = findViewById(R.id.tvTrackName)
        tvTime = findViewById(R.id.tvTime)
        seekBar = findViewById(R.id.seekBar)
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager

        mediaPlayer = MediaPlayer.create(this, R.raw.depths_of_desire)

        seekBar.max = mediaPlayer.duration
        updateTimeDisplay()

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    mediaPlayer.seekTo(progress)
                    updateTimeDisplay()
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                isUserSeeking = true
            }
            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                isUserSeeking = false
            }
        })

        findViewById<ImageButton>(R.id.btnPlay).setOnClickListener {
            if (requestAudioFocus()) {
                if (!mediaPlayer.isPlaying) {
                    mediaPlayer.start()
                    tvTrackName.text = "Аудиодорожка: music"
                    startTimeUpdater()
                }
            }
        }

        findViewById<ImageButton>(R.id.btnPause).setOnClickListener {
            if (mediaPlayer.isPlaying) {
                mediaPlayer.pause()
                tvTrackName.text = "Аудиодорожка: music (пауза)"
                stopTimeUpdater()
                updateTimeDisplay()
            }
        }

        findViewById<ImageButton>(R.id.btnStop).setOnClickListener {
            if (mediaPlayer.isPlaying || mediaPlayer.currentPosition > 0) {
                mediaPlayer.stop()
                mediaPlayer.prepare()
                mediaPlayer.seekTo(0)
                tvTrackName.text = "Аудиодорожка: music (сброшено)"
                stopTimeUpdater()
                updateTimeDisplay()
            }
            abandonAudioFocus()
        }

        mediaPlayer.setOnCompletionListener {
            tvTrackName.text = "Аудиодорожка: music (завершено)"
            stopTimeUpdater()
            updateTimeDisplay()
            abandonAudioFocus()
        }
    }
    private fun updateTimeDisplay() {
        val current = mediaPlayer.currentPosition
        val duration = mediaPlayer.duration
        tvTime.text = "${formatTime(current)} / ${formatTime(duration)}"
        if (!isUserSeeking) {
            seekBar.progress = current
        }
    }
    private fun formatTime(ms: Int): String {
        val totalSeconds = ms / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
    }
    private fun startTimeUpdater() {
        handler.removeCallbacks(updateTimeRunnable)
        handler.post(updateTimeRunnable)
    }
    private fun stopTimeUpdater() {
        handler.removeCallbacks(updateTimeRunnable)
    }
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
        stopTimeUpdater()
        abandonAudioFocus()
        mediaPlayer.release()
    }
}