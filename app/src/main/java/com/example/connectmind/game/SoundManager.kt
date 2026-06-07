package com.example.connectmind.game

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.compositionLocalOf
import com.example.connectmind.R

val LocalSoundManager = compositionLocalOf<SoundManager> {
    error("No SoundManager provided")
}

class SoundManager(context: Context) {
    private val soundPool: SoundPool

    private val winSound: Int
    private val loseSound: Int
    private val drawSound: Int
    private val rewardSound: Int
    private val achievementSound: Int
    private val buttonClickSound: Int
    private val toggleSound: Int
    private val pauseSound: Int
    private val resumeSound: Int
    private val errorSound: Int
    private val discDropSound: Int

    var isSoundEnabled: Boolean = true

    init {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        
        soundPool = SoundPool.Builder()
            .setMaxStreams(5) // Max simultaneous sounds
            .setAudioAttributes(audioAttributes)
            .build()
            
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                android.util.Log.d("SoundManager", "Successfully loaded sound ID: $sampleId")
            } else {
                android.util.Log.e("SoundManager", "Failed to load sound ID $sampleId. Error status: $status")
            }
        }

        winSound = load(context, R.raw.win)
        loseSound = load(context, R.raw.lose)
        drawSound = load(context, R.raw.draw)
        rewardSound = load(context, R.raw.reward)
        achievementSound = load(context, R.raw.achievement)
        buttonClickSound = load(context, R.raw.button_click)
        toggleSound = load(context, R.raw.toggle)
        pauseSound = load(context, R.raw.pause)
        resumeSound = load(context, R.raw.resume)
        errorSound = load(context, R.raw.error)
        discDropSound = load(context, R.raw.disc_drop_and_land)
    }

    private fun load(context: Context, resId: Int): Int {
        return try {
            val id = soundPool.load(context, resId, 1)
            android.util.Log.d("SoundManager", "Queued resource $resId for loading. Assigned ID: $id")
            id
        } catch (e: Exception) {
            android.util.Log.e("SoundManager", "Exception during soundPool.load for resource ID $resId", e)
            0
        }
    }

    private fun play(soundId: Int) {
        if (!isSoundEnabled) {
            android.util.Log.d("SoundManager", "Skipped playback: isSoundEnabled is false.")
            return
        }
        if (soundId == 0) {
            android.util.Log.e("SoundManager", "Skipped playback: soundId is 0 (failed to load).")
            return
        }
        try {
            android.util.Log.d("SoundManager", "Attempting to play sound ID: $soundId")
            val streamId = soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
            if (streamId == 0) {
                android.util.Log.e("SoundManager", "Silent Failure! soundPool.play returned streamId = 0 for soundId: $soundId. Possible causes: Audio focus, volume 0, or file not fully decoded yet.")
            } else {
                android.util.Log.d("SoundManager", "Playing successfully on streamId: $streamId")
            }
        } catch (e: Exception) {
            android.util.Log.e("SoundManager", "Exception during soundPool.play for sound ID $soundId", e)
        }
    }

    fun playWin() = play(winSound)
    fun playLose() = play(loseSound)
    fun playDraw() = play(drawSound)
    fun playReward() = play(rewardSound)
    fun playAchievement() = play(achievementSound)
    fun playButtonClick() = play(buttonClickSound)
    fun playToggle() = play(toggleSound)
    fun playPause() = play(pauseSound)
    fun playResume() = play(resumeSound)
    fun playError() = play(errorSound)
    fun playDiscDrop() = play(discDropSound)

    fun release() {
        soundPool.release()
    }
}
