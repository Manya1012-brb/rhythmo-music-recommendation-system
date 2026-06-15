package model;

public class Song {
    private String title;
    private String artist;
    private String genre;
    private int durationSeconds;
    private boolean liked;

    public Song(String title, String artist, String genre, int durationSeconds) {
        this.title = title;
        this.artist = artist;
        this.genre = genre;
        this.durationSeconds = durationSeconds;
    }

    public String getTitle()  { return title; }
    public String getArtist() { return artist; }
    public String getGenre()  { return genre; }
    public boolean isLiked()  { return liked; }
    public void setLiked(boolean liked) { this.liked = liked; }

    public String getFormattedDuration() {
        return String.format("%d:%02d", durationSeconds / 60, durationSeconds % 60);
    }

    @Override
    public String toString() { return title + " — " + artist; }
}