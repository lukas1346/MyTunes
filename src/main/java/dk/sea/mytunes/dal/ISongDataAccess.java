package dk.sea.mytunes.dal;

import dk.sea.mytunes.be.Song;

import java.sql.SQLException;
import java.util.List;

public interface ISongDataAccess {
    /**
     * Retrieves all songs in the database
     * @return a list of songs
     */
    List<Song> getAllSongs() throws SQLException;

    /**
     * Inserts a new song to the database.
     * @param song the song to insert
     * @return the created song with the generated id
     */
    Song createSong(Song song) throws SQLException;

    /**
     * Updates an existing song in the databse
     * @param song the song with updated data
     */
    void updateSong(Song song) throws SQLException;

    /**
     * Deletes a song from the database.
     * @param songId the id of the song
     */
    void deleteSong(int songId) throws SQLException;
}