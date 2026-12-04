package dk.sea.mytunes.gui.Model;

import dk.sea.mytunes.be.Song;
import dk.sea.mytunes.bll.SongManager;
import dk.sea.mytunes.bll.util.FileSaver;
import dk.sea.mytunes.factory.ManagerFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

public class SongModel {
    private final SongManager songManager;
    private final ObservableList<Song> observableSongs;
    private FileSaver fileSaver;

    public SongModel() throws IOException, SQLException {
        songManager = ManagerFactory.createSongManager();
        observableSongs = FXCollections.observableArrayList();
        observableSongs.addAll(songManager.getAllSongs());
        fileSaver = new FileSaver();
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

    public String getFilePath(File file) throws IOException {
        if (file == null) return "";
        return fileSaver.copyFileToDataDir(file);
    }

    public void getDurationInMilliseconds(File file, Consumer<Long> onDurationReady){
        if (file == null) return;
        fileSaver.getDurationInMilliseconds(file, onDurationReady);
    }
}
