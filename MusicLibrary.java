import model.Song;
import java.util.*;

public class MusicLibrary {
    private List<Song> songs = new ArrayList<>();

    public MusicLibrary() {
        // Pop
        songs.add(new Song("Blinding Lights",    "The Weeknd",     "Pop",       200));
        songs.add(new Song("Save Your Tears",    "The Weeknd",     "Pop",       215));
        songs.add(new Song("Levitating",         "Dua Lipa",       "Pop",       203));
        songs.add(new Song("Don't Start Now",    "Dua Lipa",       "Pop",       183));
        songs.add(new Song("Good 4 U",           "Olivia Rodrigo", "Pop",       178));
        songs.add(new Song("drivers license",    "Olivia Rodrigo", "Pop",       242));
        songs.add(new Song("Watermelon Sugar",   "Harry Styles",   "Pop",       174));
        songs.add(new Song("As It Was",          "Harry Styles",   "Pop",       167));
        // Hip-Hop
        songs.add(new Song("HUMBLE.",            "Kendrick Lamar", "Hip-Hop",   177));
        songs.add(new Song("God's Plan",         "Drake",          "Hip-Hop",   198));
        songs.add(new Song("Industry Baby",      "Lil Nas X",      "Hip-Hop",   212));
        songs.add(new Song("Rockstar",           "Post Malone",    "Hip-Hop",   218));
        // Electronic
        songs.add(new Song("Titanium",           "David Guetta",   "Electronic",245));
        songs.add(new Song("Clarity",            "Zedd",           "Electronic",268));
        // R&B
        songs.add(new Song("Peaches",            "Justin Bieber",  "R&B",       198));
        songs.add(new Song("Leave The Door Open","Bruno Mars",     "R&B",       242));
    }

    public List<Song> getAll() { return songs; }

    public List<Song> search(String q) {
        List<Song> res = new ArrayList<>();
        for (Song s : songs)
            if (s.getTitle().toLowerCase().contains(q.toLowerCase()) ||
                s.getArtist().toLowerCase().contains(q.toLowerCase()))
                res.add(s);
        return res;
    }
} 
