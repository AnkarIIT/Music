package com.example.music.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.music.data.remote.SongResult
import com.example.music.data.repository.MusicRepository
import com.example.music.playback.PlayableSong
import com.example.music.playback.PlaybackManager
import com.example.music.ui.features.lyrics.LyricLine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playbackManager: PlaybackManager,
    private val repository: MusicRepository
) : ViewModel() {

    val playbackState = playbackManager.playbackState
    val currentPosition = playbackManager.currentPosition
    val isPlaying = playbackManager.isPlaying
    val error = playbackManager.error
    val duration = playbackManager.duration
    val queue = playbackManager.queue
    val queueIndex = playbackManager.queueIndex
    val nowPlaying = playbackManager.nowPlaying

    private val _lyrics = MutableStateFlow<List<LyricLine>>(emptyList())
    val lyrics = _lyrics.asStateFlow()

    private val _isPreparing = MutableStateFlow(false)
    val isPreparing = _isPreparing.asStateFlow()

    private var lastLyricsSongId: String? = null

    init {
        // Auto-load lyrics whenever the song changes
        viewModelScope.launch {
            playbackManager.nowPlaying.collect { song ->
                if (song == null) {
                    _lyrics.value = emptyList()
                    lastLyricsSongId = null
                } else if (song.id != lastLyricsSongId) {
                    lastLyricsSongId = song.id
                    loadLyrics(song)
                }
            }
        }
    }

    /** Replaces the queue with [songs], starting playback at [startIndex]. */
    fun playSongs(songs: List<SongResult>, startIndex: Int = 0) {
        viewModelScope.launch {
            if (songs.isEmpty()) return@launch
            _isPreparing.value = true
            try {
                // Resolve stream URLs in parallel
                val entries = coroutineScope {
                    songs.map { song ->
                        async { song to repository.getAudioUrl(song.id).getOrNull() }
                    }.awaitAll()
                }.mapNotNull { (song, url) -> url?.let { PlayableSong(song, it) } }
                if (entries.isNotEmpty()) {
                    playbackManager.playQueue(entries, startIndex.coerceAtMost(entries.lastIndex))
                }
            } finally {
                _isPreparing.value = false
            }
        }
    }

    /** Play a single song: replaces an empty queue, otherwise inserts after the current one. */
    fun playSong(song: SongResult) {
        if (playbackManager.hasQueue()) {
            playSongsAndPlayNext(song)
        } else {
            playSongs(listOf(song), 0)
        }
    }

    /** "Play next" — inserts [song] right after the currently playing one. */
    fun playNext(song: SongResult) {
        playSongsAndPlayNext(song)
    }

    private fun playSongsAndPlayNext(song: SongResult) {
        viewModelScope.launch {
            val url = repository.getAudioUrl(song.id).getOrNull() ?: return@launch
            playbackManager.playNext(PlayableSong(song, url))
        }
    }

    private fun loadLyrics(song: SongResult) {
        viewModelScope.launch {
            repository.getLyrics(song.title, song.artist)
                .onSuccess { _lyrics.value = it }
                .onFailure { _lyrics.value = emptyList() }
        }
    }

    // ---------- Transport ----------

    fun playPause() = playbackManager.playPause()
    fun seekTo(positionMs: Long) = playbackManager.seekTo(positionMs)
    fun skipNext() = playbackManager.skipNext()
    fun skipPrevious() = playbackManager.skipPrevious()
    fun setRepeatMode(mode: Int) = playbackManager.setRepeatMode(mode)
    fun setShuffle(enabled: Boolean) = playbackManager.setShuffle(enabled)

    // ---------- Queue ----------

    fun playAt(index: Int) = playbackManager.skipTo(index)
    fun moveQueueItem(from: Int, to: Int) = playbackManager.moveQueueItem(from, to)
    fun removeFromQueue(index: Int) = playbackManager.removeFromQueue(index)

    fun clearError() {
        playbackManager.clearError()
    }

    override fun onCleared() {
        playbackManager.release()
        super.onCleared()
    }
}