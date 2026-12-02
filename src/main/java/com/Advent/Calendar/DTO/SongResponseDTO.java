package com.Advent.Calendar.DTO;

import java.time.LocalDate;

public class SongResponseDTO {

    private Long id;
    private String title;
    private String artist;
    private String album;
    private String coverURL;
    private String curiosity;
    private LocalDate date;
    
    public SongResponseDTO() {
    }

    public SongResponseDTO(Long id, String title, String artist, String album, String coverURL,
            String curiosity, LocalDate date) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.album = album;
        this.coverURL = coverURL;

        this.curiosity = curiosity;
        this.date = date;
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

    public String getCoverURL() {
        return coverURL;
    }

    public void setCoverURL(String coverURL) {
        this.coverURL = coverURL;
    }

    public String getCuriosity() {
        return curiosity;
    }

    public void setCuriosity(String curiosity) {
        this.curiosity = curiosity;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}
