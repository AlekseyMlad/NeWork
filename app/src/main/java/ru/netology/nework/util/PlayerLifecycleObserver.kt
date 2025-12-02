package ru.netology.nework.util

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

class PlayerLifecycleObserver(
    private val player: ExoPlayer?,
) : DefaultLifecycleObserver {
    override fun onResume(owner: LifecycleOwner) {
        player?.play()
    }

    override fun onPause(owner: LifecycleOwner) {
        player?.pause()
    }

    override fun onStop(owner: LifecycleOwner) {
        player?.let {
            if (it.playbackState != Player.STATE_IDLE) {
                it.stop()
            }
        }
    }

    override fun onDestroy(owner: LifecycleOwner) {
        player?.release()
    }
}