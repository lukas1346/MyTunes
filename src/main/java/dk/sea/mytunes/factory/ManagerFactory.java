package dk.sea.mytunes.factory;

import dk.sea.mytunes.bll.PlaylistManager;
import dk.sea.mytunes.bll.SongManager;
import dk.sea.mytunes.dal.PlaylistDAO;
import dk.sea.mytunes.dal.SongDAO;

import java.io.IOException;

public class ManagerFactory {

    public static SongManager createSongManager() throws IOException {
        return new SongManager(new SongDAO());
    }

    public static PlaylistManager createPlaylistManager() throws IOException {
        return new PlaylistManager(new PlaylistDAO());
    }
}
