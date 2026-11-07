package com.Advent.Calendar.Service.Impl;

import java.util.Scanner;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.Advent.Calendar.Model.Song;
import com.Advent.Calendar.Service.SpotifyService;

import se.michaelthelin.spotify.SpotifyApi;
import se.michaelthelin.spotify.model_objects.credentials.ClientCredentials;
import se.michaelthelin.spotify.model_objects.specification.Paging;
import se.michaelthelin.spotify.model_objects.specification.Track;

@Service
public class SpotifyServiceImpl implements SpotifyService {

    private final SpotifyApi spotifyApi;

    public SpotifyServiceImpl(
    
        @Value ("${spotify.client.id}") String clientID,
        @Value ("${spotify.client.secret}") String clientSecret) {

            this.spotifyApi = new SpotifyApi.Builder()
            .setClientId(clientID)
            .setClientSecret(clientSecret)
            .build();
    }

    private void authenticate() {
        try {
            ClientCredentials credentials = spotifyApi.clientCredentials().build().execute();
            spotifyApi.setAccessToken(credentials.getAccessToken());
            System.out.println("Spotify API authenticated successfully.");
        } catch (Exception e) {
            System.err.println("Error authenticating with Spotify API: " + e.getMessage());
        }
    }

    @Override
    public Song searchForOptions(String artist, String title, Scanner keyboard) {
        
        try {
            authenticate();

            String query = "artist:" + artist + " track:" + title;

            Paging<Track> result = spotifyApi.searchTracks(query)
            .limit(3)
            .build()
            .execute();

            Track[] tracks = result.getItems();

            if (tracks != null && tracks.length > 0) {

                for (int i = 0; i < tracks.length; i++) {
                    Track track = tracks[i];

                    String trackTitle = track.getName();
                    String trackArtist = track.getArtists()[0].getName();
                    String trackAlbum = track.getAlbum().getImages()[0].getUrl();

                    System.out.println(
                            (i + 1) + "- artist: " + trackArtist + " | title: " + trackTitle + " | albumCover: " + trackAlbum);
                }
                System.out.println("0- Omitir canción");

                int choice = keyboard.nextInt();
                keyboard.nextLine().trim();

                if (choice > 0 && choice <= tracks.length) {

                    Track selectedTrack = tracks[choice - 1];

                    Song song = new Song();
                    song.setArtist(selectedTrack.getArtists()[0].getName());
                    song.setTitle(selectedTrack.getName());
                    song.setAlbum(selectedTrack.getAlbum().getName());

                    if (selectedTrack.getAlbum().getImages().length > 0) {
                        song.setCoverURL(selectedTrack.getAlbum().getImages()[0].getUrl());
                    }
                    if (selectedTrack.getPreviewUrl() != null) {
                        song.setPreviewURL(selectedTrack.getPreviewUrl());
                    }

                    return song;
                } else {
                    System.out.println("Omitiendo canción.");
                }

            }
        } catch (Exception e) {
            System.err.println("Error al buscar en Spotify: " + e.getMessage());
        }
        
        return null;
    }

}
