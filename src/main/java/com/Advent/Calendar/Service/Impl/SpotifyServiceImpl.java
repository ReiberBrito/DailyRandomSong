package com.Advent.Calendar.Service.Impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import se.michaelthelin.spotify.SpotifyApi;
import se.michaelthelin.spotify.model_objects.credentials.ClientCredentials;
import se.michaelthelin.spotify.model_objects.specification.Paging;
import se.michaelthelin.spotify.model_objects.specification.Track;

@Service
public class SpotifyServiceImpl {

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

    public void checkAPI(String artist, String title) {

        System.out.println("Buscando en Spotify: Artista: " + artist + " | Canción: " + title);

        try {
            authenticate();

            String query = "artist:" + artist + " track:" + title;

            Paging<Track> result = spotifyApi.searchTracks(query)
            .limit(3)
            .build()
            .execute();

            Track[] tracks = result.getItems();

            if (tracks != null && tracks.length > 0) {
                System.out.println("Canciones encontradas: " + tracks.length);

                for (int i = 0; i < tracks.length; i++) {
                    Track track = tracks[i];

                    System.out.println("Opción " + (i + 1) + ":");
                    System.out.println("Título: " + track.getName());
                    System.out.println("Artista: " + track.getArtists()[0].getName());
                    System.out.println("Álbum: " + track.getAlbum().getName());
                    System.out.println("Preview 30s: " + (track.getPreviewUrl() != null ? track.getPreviewUrl() : "No disponible"));

                    if (track.getAlbum().getImages().length > 0) {
                        System.out.println("Portada: " + track.getAlbum().getImages()[0].getUrl());
                    }

                }
            } else {
                System.out.println("No se encontraron resultados en Spotify.");

            }
        } catch (Exception e) {
            System.err.println("Error al buscar en Spotify: " + e.getMessage());
        }
    }

    @EventListener (ApplicationReadyEvent.class)
    public void checkSpotifyAPI() {
        checkAPI("Tenso", "Malditos Malnacidos");
    }

}
