package com.example.musicapp.presentation.screens.player

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.musicapp.data.remote.ApiConfig
import com.example.musicapp.domain.model.Track
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.net.URLEncoder
import javax.inject.Inject

data class PlayerState(
    val currentTrack: Track? = null,
    val isPlaying: Boolean = false,
    val queue: List<Track> = emptyList(),
    val currentIndex: Int = -1,
    val progress: Float = 0f,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val error: String? = null
)

@HiltViewModel
class PlayerViewModel @Inject constructor(
    @ApplicationContext context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(PlayerState())
    val state: StateFlow<PlayerState> = _state

    private val exoPlayer: ExoPlayer = ExoPlayer.Builder(context).build()

    companion object {
        private const val TAG = "PlayerViewModel"
    }

    init {
        exoPlayer.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _state.value = _state.value.copy(isPlaying = isPlaying)
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                Log.d(TAG, "Playback state: $playbackState")
                if (playbackState == Player.STATE_ENDED) {
                    next()
                }
                if (playbackState == Player.STATE_READY) {
                    _state.value = _state.value.copy(
                        durationMs = exoPlayer.duration.coerceAtLeast(0),
                        error = null
                    )
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                Log.e(TAG, "Player error: ${error.message}", error)
                _state.value = _state.value.copy(
                    isPlaying = false,
                    error = error.message
                )
            }
        })
        startProgressUpdater()
    }

    private fun startProgressUpdater() {
        viewModelScope.launch {
            while (true) {
                delay(500)
                if (exoPlayer.playbackState == Player.STATE_READY ||
                    exoPlayer.playbackState == Player.STATE_BUFFERING
                ) {
                    val duration = exoPlayer.duration.coerceAtLeast(1)
                    val position = exoPlayer.currentPosition
                    val progress = if (duration > 0) position.toFloat() / duration else 0f
                    _state.value = _state.value.copy(
                        progress = progress.coerceIn(0f, 1f),
                        currentPositionMs = position,
                        durationMs = duration
                    )
                }
            }
        }
    }

    private fun buildAudioUrl(audioUrl: String): String {
        val path = audioUrl.removePrefix("/")
        val encodedPath = path.split("/").joinToString("/") { segment ->
            URLEncoder.encode(segment, "UTF-8").replace("+", "%20")
        }
        val fullUrl = ApiConfig.BASE_URL + encodedPath
        Log.d(TAG, "Audio URL: $fullUrl")
        return fullUrl
    }

    private fun startPlayback(track: Track) {
        val url = buildAudioUrl(track.audioUrl)
        Log.d(TAG, "Starting playback: ${track.title} -> $url")
        exoPlayer.stop()
        exoPlayer.setMediaItem(MediaItem.fromUri(Uri.parse(url)))
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    fun playTrack(track: Track, queue: List<Track> = emptyList()) {
        val trackQueue = queue.ifEmpty { listOf(track) }
        val index = trackQueue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        _state.value = PlayerState(
            currentTrack = track,
            isPlaying = true,
            queue = trackQueue,
            currentIndex = index,
            progress = 0f,
            currentPositionMs = 0L,
            durationMs = 0L,
            error = null
        )
        startPlayback(track)
    }

    fun togglePlayPause() {
        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
    }

    fun next() {
        val current = _state.value
        if (current.queue.isEmpty()) return
        val nextIndex = (current.currentIndex + 1) % current.queue.size
        val nextTrack = current.queue[nextIndex]
        _state.value = current.copy(
            currentTrack = nextTrack,
            currentIndex = nextIndex,
            isPlaying = true,
            progress = 0f,
            currentPositionMs = 0L,
            error = null
        )
        startPlayback(nextTrack)
    }

    fun previous() {
        val current = _state.value
        if (current.queue.isEmpty()) return
        val prevIndex = if (current.currentIndex > 0) current.currentIndex - 1 else current.queue.size - 1
        val prevTrack = current.queue[prevIndex]
        _state.value = current.copy(
            currentTrack = prevTrack,
            currentIndex = prevIndex,
            isPlaying = true,
            progress = 0f,
            currentPositionMs = 0L,
            error = null
        )
        startPlayback(prevTrack)
    }

    fun seekTo(progress: Float) {
        val positionMs = (exoPlayer.duration * progress).toLong()
        exoPlayer.seekTo(positionMs)
        _state.value = _state.value.copy(progress = progress)
    }

    val hasTrack: Boolean get() = _state.value.currentTrack != null

    override fun onCleared() {
        super.onCleared()
        exoPlayer.release()
    }
}
