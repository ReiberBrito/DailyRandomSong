package com.Advent.Calendar.Model;

import java.time.LocalDate;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table (name = "Songs")
public class Song {

    @Id
    @Column (name = "id")
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (name = "title", nullable = false)
    private String title;

    @Column (name = "artist", nullable = false)
    private String artist;

    @Column (name = "album", nullable = false)
    private String album;

    @Column (name = "coverURL", length = 500)
    private String coverURL;

    @Column (name = "previewURL", length = 500)
    private String previewURL;

    @Column (name = "played", nullable = false)
    private boolean played = false;

    @Column (name = "date", nullable = true)
    private LocalDate date;

    @OneToOne (mappedBy = "song", cascade = CascadeType.ALL)
    private Curiosity curiosity;

    public Song(Long id, String title, String artist, String album, String coverURL, String previewURL, boolean played,
            LocalDate date, Curiosity curiosity) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.album = album;
        this.coverURL = coverURL;
        this.previewURL = previewURL;
        this.played = played;
        this.date = date;
        this.curiosity = curiosity;
    }

    public Song() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getAlbum() {
        return album;
    }

    public void setAlbum(String album) {
        this.album = album;
    }

    public boolean isPlayed() {
        return played;
    }

    public void setPlayed(boolean played) {
        this.played = played;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Curiosity getCuriosity() {
        return curiosity;
    }

    public void setCuriosity(Curiosity curiosity) {
        this.curiosity = curiosity;
    }

    public String getCoverURL() {
        return coverURL;
    }

    public void setCoverURL(String coverURL) {
        this.coverURL = coverURL;
    }

    public String getPreviewURL() {
        return previewURL;
    }

    public void setPreviewURL(String previewURL) {
        this.previewURL = previewURL;
    }

}
