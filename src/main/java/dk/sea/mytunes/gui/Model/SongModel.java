package dk.sea.mytunes.gui.Model;

import dk.sea.mytunes.be.Song;
import dk.sea.mytunes.bll.SongManager;
import dk.sea.mytunes.factory.ManagerFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class SongModel {
    private final SongManager songManager;
    private final ObservableList<Song> observableSongs;

    public SongModel() throws IOException, SQLException {
        songManager = ManagerFactory.createSongManager();
        observableSongs = FXCollections.observableArrayList();
        observableSongs.addAll(songManager.getAllSongs());
    }

    public ObservableList<Song> getObservableSongs() {
        return observableSongs;
    }

    public void searchSong(String query) throws SQLException, IOException {
        List<Song> searchResults = songManager.searchSongs(query);
        observableSongs.setAll(searchResults);
    }

    public Song createSong(Song song) throws SQLException, IOException {
        Song newSong = songManager.createSong(song);
        if (newSong != null) {
            observableSongs.add(newSong);
        }
        return newSong;
    }

    public void updateSong(Song song) throws SQLException, IOException {
        songManager.updateSong(song);

        for (int i = 0; i < observableSongs.size(); i++) {
            if (observableSongs.get(i).getId() == song.getId()) {
                observableSongs.set(i, song);
                break;
            }
        }
    }

    public void deleteSong(Song song) throws SQLException, IOException {
        songManager.deleteSong(song);
        observableSongs.remove(song);
    }
}
