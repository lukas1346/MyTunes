package dk.sea.mytunes.bll.util;

import dk.sea.mytunes.be.Song;

import java.util.ArrayList;
import java.util.List;

public class SongSearcher {
    /**
     * Filters a list of songs by matching the query against each song's title or artist (case-insensitive).
     *
     * @param searchBase the list of songs to search through
     * @param query      the search text to match
     * @return a list of matching songs, or an empty list if there is no match
     */
    public List<Song> search(List<Song> searchBase, String query) {
        List<Song> searchResult = new ArrayList<>();
        for (Song song : searchBase) {
            if (compareToSongTitle(query, song) || comparetoSongArtist(query, song)) {
                searchResult.add(song);
            }
        }
        return searchResult;
    }

    /**
     * Checks whether the song's artist contains the search query, ignoring case.
     *
     * @param query the search text to match
     * @param song  the song whose artist is checked
     * @return {@code true} if the artist contains {@code query}, {@code false} otherwise
     */
    private boolean comparetoSongArtist(String query, Song song) {
        return song.getArtist().toLowerCase().contains(query.toLowerCase());
    }

    /**
     * Checks whether the song's title contains the search query, ignoring case.
     *
     * @param query the search text to match
     * @param song  the song whose title is checked
     * @return {@code true} if the title contains {@code query}, {@code false} otherwise
     */
    private boolean compareToSongTitle(String query, Song song) {
        return song.getTitle().toLowerCase().contains(query.toLowerCase());
    }
}
