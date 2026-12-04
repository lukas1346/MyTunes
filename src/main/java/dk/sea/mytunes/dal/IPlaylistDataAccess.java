package dk.sea.mytunes.dal;

import dk.sea.mytunes.be.Playlist;
import dk.sea.mytunes.be.Song;

import java.sql.SQLException;
import java.util.List;

public interface IPlaylistDataAccess {

    /**
     * Retrieves all playlists in the database
     * @return a list of all playlists in the database
     */
    List<Playlist> getAllPlaylists() throws SQLException;

    /**
     * Inserts a new playlist to the database.
     * @param playlist the playlist to insert.
     * @return the created playlist with the generated id
     */
    Playlist createPlaylist(Playlist playlist) throws SQLException;

    /**
     * Updates an existing playlist in the database.
     * @param playlist the playlist with updated data.
     */
    void updatePlaylist(Playlist playlist) throws SQLException;

    /**
     * Deletes a playlist from the database
     * @param playlistId the id of the playlist
     */
    void deletePlaylist(int playlistId) throws SQLException;

    /**
     * Retrieves all songs in a specified playlist
     * @param playlistId the id of the playlist
     * @return a list of songs in the playlist, or an empty list.
     */
    List<Song> getSongsInPlaylist(int playlistId) throws SQLException;

    /**
     * Adds a specific song to a specific playlist
     * @param playlistId the id of the playlist
     * @param songId the id of the song
     */
    void addSongToPlaylist(int playlistId, int songId) throws SQLException;

    /**
     * Removes a specific song from a specific playlist
     * @param playlistId the id of the playlist
     * @param songId the id of the song
     */
    void removeSongFromPlaylist(int playlistId, int songId) throws SQLException;

    /**
     * Swaps the position of two songs in a specified playlist
     * @param playlistId the id of the playlist
     * @param originalPosition the position of the song to move
     * @param positionToSwap the position of the song to swap with.
     */
    void swapSongPosition(int playlistId, int originalPosition, int positionToSwap) throws SQLException;
}
