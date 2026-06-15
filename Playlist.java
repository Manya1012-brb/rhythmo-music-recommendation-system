package model;

import java.util.ArrayList;
import java.util.List;

public class Playlist {
    private String name;
    private List<Song> songs = new ArrayList<>();

    public Playlist(String name) { this.name = name; }

    public void addSong(Song s)    { if (!songs.contains(s)) songs.add(s); }
    public void removeSong(Song s) { songs.remove(s); }
    public boolean contains(Song s){ return songs.contains(s); }

    public List<Song> getSongs() { return songs; }
    public String getName()      { return name; }

    @Override
    public String toString() { return name; }
}