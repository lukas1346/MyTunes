package dk.sea.mytunes.gui.Model;

import dk.sea.mytunes.be.Playlist;
import dk.sea.mytunes.be.Song;
import dk.sea.mytunes.bll.PlaylistManager;
import dk.sea.mytunes.factory.ManagerFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;

public class PlaylistModel {
    private final ObservableList<Playlist> observablePlaylists;
    private final ObservableList<Song> observableListSongsInPlaylist;
    PlaylistManager playlistManager;

    public PlaylistModel() throws IOException, SQLException {
        playlistManager = ManagerFactory.createPlaylistManager();
        observablePlaylists = FXCollections.observableArrayList();
        observableListSongsInPlaylist = FXCollections.observableArrayList();
        observablePlaylists.addAll(playlistManager.getAllPlaylists());
    }

    public ObservableList<Playlist> getObservablePlaylists() {
        return observablePlaylists;
    }

    public ObservableList<Song> getObservableListSongsInPlaylist() {
        return observableListSongsInPlaylist;
    }

    public Playlist createPlaylist(Playlist playlist) throws SQLException, IOException {
        Playlist newPlaylist = playlistManager.createPlaylist(playlist);
        if (newPlaylist != null) {
            observablePlaylists.add(newPlaylist);
        }
        return newPlaylist;
    }

    public void updatePlaylist(Playlist playlist) throws SQLException, IOException {
        playlistManager.updatePlaylist(playlist);
        int index = observablePlaylists.indexOf(playlist);
        observablePlaylists.set(index, playlist);
    }

    public void deletePlaylist(Playlist playlist) throws SQLException, IOException {
        playlistManager.deletePlaylist(playlist);
        observablePlaylists.remove(playlist);
    }

    public void addSongToPlaylist(Playlist playlist, Song song) throws SQLException, IOException {
        if (!playlistManager.songAlreadyInPlaylist(playlist, song)) {
            playlistManager.addSongToPlaylist(playlist, song);
            observableListSongsInPlaylist.add(song);
        }
    }

    public ObservableList<Song> getSongsInPlaylist(Playlist selectedPlaylist) throws SQLException, IOException {
        observableListSongsInPlaylist.setAll(playlistManager.getSongsInPlaylist(selectedPlaylist));
        return observableListSongsInPlaylist;
    }

    public void removeSongFromPlaylist(Playlist playlist, Song song) throws SQLException, IOException {
        playlistManager.removeSongFromPlaylist(playlist, song);
        observableListSongsInPlaylist.remove(song);
    }

    public void moveSongPosition(Playlist playlist, Song song, boolean up) throws SQLException, IOException {
        int index = observableListSongsInPlaylist.indexOf(song);
        if (index < 0) return;
        int indexToSwapWith = up ? index - 1 : index + 1;
        if (indexToSwapWith < 0 || indexToSwapWith >= observableListSongsInPlaylist.size()) {
            return;
        }
        playlistManager.moveSong(playlist, song, up);
        Collections.swap(playlist.getSongs(), index, indexToSwapWith);
        Collections.swap(observableListSongsInPlaylist, index, indexToSwapWith);
    }
}
