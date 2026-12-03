package dk.sea.mytunes.dal;

import dk.sea.mytunes.be.Song;

import java.sql.SQLException;
import java.util.List;

public interface ISongDataAccess {
    List<Song> getAllSongs() throws SQLException;

    Song createSong(Song song) throws SQLException;

    void updateSong(Song song) throws SQLException;

    void deleteSong(Song song) throws SQLException;

    Song getSongById(Song song) throws SQLException;
}