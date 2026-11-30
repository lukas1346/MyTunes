package dk.sea.mytunes.dal;

import com.microsoft.sqlserver.jdbc.SQLServerException;
import dk.sea.mytunes.be.Playlist;
import dk.sea.mytunes.be.Song;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public interface IPlaylistDataAccess {

    List<Playlist> getAllPlaylists() throws SQLException;

    Playlist createPlaylist(Playlist playlist) throws SQLException;

    void updatePlaylist(Playlist playlist) throws SQLException;

    void deletePlaylist(Playlist playlist) throws SQLException;

    List<Song> getSongsInPlaylist(int playlistId) throws SQLException;

    void addSongToPlaylist(int playlistId, int songId) throws SQLException;

    void removeSongFromPlaylist(int playlistId, int songId) throws SQLException;

    void swapSongPosition(int playlistId, int originalPosition, int positionToSwap) throws SQLException;
}
