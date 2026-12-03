package dk.sea.mytunes.gui.Model;

import dk.sea.mytunes.be.Playlist;
import dk.sea.mytunes.be.Song;
import dk.sea.mytunes.bll.MusicPlayer;

import java.util.List;
import java.util.function.Consumer;

public class MusicModel {
    private final MusicPlayer musicPlayer;

    public MusicModel() {
        this.musicPlayer = new MusicPlayer();
    }

    public void playSongFromList(List<Song> songs, int index) {
        musicPlayer.playSongFromList(songs, index);
    }

    public void playSongFromPlaylist(Playlist playlist, List<Song> songs, int index) {
        musicPlayer.playSongFromPlaylist(playlist, songs, index);
    }

    public void removeSongFromQueue(Song song) {
        musicPlayer.removeSongFromQueue(song);
    }

    public void removeSongFromPlaylistQueue(Playlist playlist, Song song) {
        musicPlayer.removeSongFromPlaylistQueue(playlist, song);
    }

    public void removePlaylistQueue(Playlist playlist) {
        musicPlayer.removePlaylistQueue(playlist);
    }


    public void updateCurrentSong(Song song) {
        musicPlayer.updateCurrentSong(song);
    }

    public void playNextSong() {
        musicPlayer.playNextSong();
    }

    public void playPrevious() {
        musicPlayer.playPrevious();
    }

    public void pause() {
        musicPlayer.pause();
    }

    public void resume() {
        musicPlayer.resume();
    }

    public void setVolume(double volume) {
        musicPlayer.setVolume(volume);
    }

    public long getCurrentTime() {
        return musicPlayer.getCurrentTime();
    }

    public void setTime(long milliseconds) {
        musicPlayer.setTime(milliseconds);
    }

    public Song getCurrentSong() {
        return musicPlayer.getCurrentSong();
    }

    public boolean isPlaying() {
        return musicPlayer.isPlaying();
    }

    public void setOnSongChange(Consumer<Song> callback) {
        musicPlayer.setOnSongChange(callback);
    }

    public void setOnError(Consumer<Throwable> callback) {
        musicPlayer.setOnError(callback);
    }
}
