package dk.sea.mytunes.bll;

import dk.sea.mytunes.be.Playlist;
import dk.sea.mytunes.be.Song;
import dk.sea.mytunes.dal.IPlaylistDataAccess;

import java.sql.SQLException;
import java.util.List;

public class PlaylistManager {

    private final IPlaylistDataAccess playlistDAO;

    public PlaylistManager(IPlaylistDataAccess playlistDAO) {
        this.playlistDAO = playlistDAO;
    }

    public List<Playlist> getAllPlaylists() throws SQLException {
        return playlistDAO.getAllPlaylists();
    }

    public Playlist createPlaylist(Playlist playlist) throws SQLException {
        return playlistDAO.createPlaylist(playlist);
    }

    public void updatePlaylist(Playlist playlist) throws SQLException {
        playlistDAO.updatePlaylist(playlist);
    }

    public void deletePlaylist(Playlist playlist) throws SQLException {
        playlistDAO.deletePlaylist(playlist.getId());
    }

    public List<Song> getSongsInPlaylist(Playlist playlist) throws SQLException {
        playlist.setSongs(playlistDAO.getSongsInPlaylist(playlist.getId()));
        return playlist.getSongs();
    }

    public void addSongToPlaylist(Playlist playlist, Song song) throws SQLException {
        playlistDAO.addSongToPlaylist(playlist.getId(), song.getId());
        playlist.getSongs().add(song);
    }

    public void removeSongFromPlaylist(Playlist playlist, Song song) throws SQLException {
        playlistDAO.removeSongFromPlaylist(playlist.getId(), song.getId());
        playlist.getSongs().removeIf(s -> s.getId() == song.getId());
    }

    /**
     * Swaps a song's position with its adjacent neighbor in the playlist database.
     *
     * @param playlist the playlist containing the song
     * @param song     the song to move
     * @param moveUp   {@code true} to move up, {@code false} to move down
     */
    public void moveSong(Playlist playlist, Song song, boolean moveUp) throws SQLException {
        int originalPosition = playlist.getSongs().indexOf(song) + 1;
        int positionToSwap = moveUp ? originalPosition - 1 : originalPosition + 1;
        if (positionToSwap < 1 || positionToSwap > playlist.getSongs().size()) return;
        playlistDAO.swapSongPosition(playlist.getId(), originalPosition, positionToSwap);
    }

    /**
     * Checks whether a song is already present in the given playlist.
     * @param playlist the playlist to check
     * @param song     the song to look for
     * @return {@code true} if the song is in the playlist, {@code false} otherwise
     */
    public boolean songAlreadyInPlaylist(Playlist playlist, Song song) {
        for (Song s : playlist.getSongs()) {
            if (s.getId() == song.getId()) return true;
        }
        return false;
    }
}
