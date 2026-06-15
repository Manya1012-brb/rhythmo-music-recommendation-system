import model.Playlist;
import model.Song;
import java.util.*;

public class RecommendationEngine {
    private MusicLibrary library;

    public RecommendationEngine(MusicLibrary lib) { this.library = lib; }

    public List<Song> recommend(Playlist playlist, int max) {
        Map<String, Integer> genreScore  = new HashMap<>();
        Map<String, Integer> artistScore = new HashMap<>();

        for (Song s : playlist.getSongs()) {
            genreScore.merge(s.getGenre(),   1, Integer::sum);
            artistScore.merge(s.getArtist(), 1, Integer::sum);
        }

        List<Song> candidates = new ArrayList<>();
        for (Song s : library.getAll())
            if (!playlist.contains(s)) candidates.add(s);

        candidates.sort((a, b) -> {
            int sa = artistScore.getOrDefault(a.getArtist(), 0) * 2
                   + genreScore.getOrDefault(a.getGenre(), 0);
            int sb = artistScore.getOrDefault(b.getArtist(), 0) * 2
                   + genreScore.getOrDefault(b.getGenre(), 0);
            return Integer.compare(sb, sa);
        });

        return candidates.subList(0, Math.min(max, candidates.size()));
    }
}