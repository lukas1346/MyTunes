package dk.sea.mytunes.bll;

import dk.sea.mytunes.be.Song;
import dk.sea.mytunes.be.Playlist;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class MusicPlayer {

    private MediaPlayer mediaPlayer;
    private Consumer<Song> songChanged;
    private Consumer<Throwable> errorCallback;

    private List<Song> playbackQueue = new ArrayList<>();
    private Playlist activePlaylist;
    private Song currentSong;
    private double currentVolume = 0.5;

    /**
     * Replaces the active playback queue with a copy of the given song list and starts playing at {@code index}
     * @param songs the list of songs to queue
     * @param index the 0-based position of the song to play
     */
    public void playSongFromList(List<Song> songs, int index) {
        startQueue(songs, index, null);
    }

    public void playSongFromPlaylist(Playlist playlist, List<Song> songs, int index) {
        startQueue(songs, index, playlist);
    }

    private void startQueue(List<Song> songs, int index, Playlist playlist) {
        if (songs == null || songs.isEmpty() || index < 0 || index >= songs.size()) {
            return;
        }
        playbackQueue = new ArrayList<>(songs);
        activePlaylist = playlist;

        loadAndPlaySong(playbackQueue.get(index));
    }

    private void loadAndPlaySong(Song song) {
        stopSong();
        currentSong = song;

        File file = new File(song.getFilePath());
        Media media = new Media(file.toURI().toString());
        mediaPlayer = new MediaPlayer(media);
        setVolume(currentVolume);

        mediaPlayer.setOnError(() -> {
            if (errorCallback != null) {
                errorCallback.accept(mediaPlayer.getError());
            }
        });

        mediaPlayer.setOnEndOfMedia(this::playNextSong);
        mediaPlayer.play();

        if (songChanged != null) {
            songChanged.accept(song);
        }
    }

    /**
     * Plays the next song in the queue, and wraps around to the first song if currently at the last song.
     */
    public void playNextSong() {
        if (playbackQueue.isEmpty() || currentSong == null) return;

        int index = indexOfSong(playbackQueue, currentSong);

        if (index == -1) {
            index = 0;
        } else {
            index = (index + 1) % playbackQueue.size();
        }

        loadAndPlaySong(playbackQueue.get(index));
    }

    /**
     * Plays the previous song in the queue, and wrap around to the last song if currently at the first song.
     */
    public void playPrevious() {
        if (playbackQueue.isEmpty() || currentSong == null) return;

        int index = indexOfSong(playbackQueue, currentSong);

        if (index == -1) {
            index = 0;
        } else {
            index--;

            if (index < 0) {
                index = playbackQueue.size() - 1;
            }
        }

        loadAndPlaySong(playbackQueue.get(index));
    }

    /**
     * Removes a song from the active playback queue.
     * <p>
     *     If the removed song is currently playing, playback immediately skips to the next song
     *     or stops if the queue becomes empty
     * </p>
     * @param song the song to remove
     */
    public void removeSongFromQueue(Song song) {
        if (song == null) return;

        int index = indexOfSong(playbackQueue, song);

        if (index == -1) return;

        boolean isCurrentSong = currentSong != null
                && currentSong.getId() == song.getId();

        playbackQueue.remove(index);

        if (!isCurrentSong) return;

        if (playbackQueue.isEmpty()) {
            stopPlayback();
            return;
        }

        int nextIndex = index % playbackQueue.size();
        loadAndPlaySong(playbackQueue.get(nextIndex));
    }

    /**
     * Removes a song from the queue only if the specified playlist is currently active.
     * @param playlist the playlist from which the song was removed
     * @param song the song to remove
     */
    public void removeSongFromPlaylistQueue(Playlist playlist, Song song) {
        if (activePlaylist == playlist) {
            removeSongFromQueue(song);
        }
    }

    /**
     * Stops playback and clears the queue if the deleted playlist is currently active.
     * @param playlist the deleted playlist
     */
    public void removePlaylistQueue(Playlist playlist) {
        if (activePlaylist == playlist) {
            stopPlayback();
        }
    }

    /**
     * Stops playback, disposes the media player, and clears the current song and queue.
     */
    public void stopPlayback() {
        stopSong();
        currentSong = null;
        playbackQueue.clear();
        activePlaylist = null;
    }

    private int indexOfSong(List<Song> songs, Song target) {
        for (int i = 0; i < songs.size(); i++) {
            if (songs.get(i).getId() == target.getId()) {
                return i;
            }
        }

        return -1;
    }

    /**
     * Replaces the metadata and reloads the media source for the currently playing song.
     * @param updatedSong the edited song with updated details or file path
     */
    public void updateCurrentSong(Song updatedSong) {
        if (currentSong == null || currentSong.getId() != updatedSong.getId()) {
            return;
        }

        boolean wasPlaying = isPlaying();
        double volume = mediaPlayer.getVolume();

        for (int i = 0; i < playbackQueue.size(); i++) {
            if (playbackQueue.get(i).getId() == updatedSong.getId()) {
                playbackQueue.set(i, updatedSong);
            }
        }

        currentSong = updatedSong;
        stopSong();

        File file = new File(updatedSong.getFilePath());
        Media media = new Media(file.toURI().toString());
        MediaPlayer newPlayer = new MediaPlayer(media);

        mediaPlayer = newPlayer;

        newPlayer.setOnError(() -> {
            if (errorCallback != null) {
                errorCallback.accept(newPlayer.getError());
            }
        });

        newPlayer.setOnEndOfMedia(this::playNextSong);
        newPlayer.setVolume(volume);

        newPlayer.setOnReady(() -> {
            if (wasPlaying) {
                newPlayer.play();
            }
        });

        if (songChanged != null) {
            songChanged.accept(updatedSong);
        }
    }

    public boolean isPlaying() {
        return mediaPlayer != null
                && mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING;
    }

    public Song getCurrentSong() {
        return currentSong;
    }

    public void pause() {
        if (mediaPlayer != null) {
            mediaPlayer.pause();
        }
    }

    public void resume() {
        if (mediaPlayer != null) {
            mediaPlayer.play();
        }
    }

    public void setVolume(double volume) {
        if (mediaPlayer != null) {
            currentVolume = volume;
            mediaPlayer.setVolume(currentVolume);
        }
    }

    public long getCurrentTime() {
        if (mediaPlayer != null) {
            return Math.round(mediaPlayer.getCurrentTime().toMillis());
        }
        return 0;
    }

    public void setTime(long milliseconds) {
        if (mediaPlayer != null) {
            mediaPlayer.seek(Duration.millis(milliseconds));
        }
    }

    public void setOnSongChange(Consumer<Song> callback) {
        songChanged = callback;
    }

    public void setOnError(Consumer<Throwable> callback) {
        errorCallback = callback;
    }

    private void stopSong() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
    }
}
