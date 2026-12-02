package com.Advent.Calendar.Service;

import java.util.Scanner;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.Advent.Calendar.Model.Song;

import tools.jackson.databind.JsonNode;

@Service
public class DeezerService {

    private RestTemplate restTemplate = new RestTemplate();

    @SuppressWarnings("deprecation")
    public Song searchForOptions(String artist, String title, Scanner keyboard) {

        String url = "https://api.deezer.com/search?q=" + artist + " " + title;

        try {

            JsonNode response = this.restTemplate.getForObject(url, JsonNode.class);

            if (response != null && response.has("data") && response.get("data").size() > 0) {

                JsonNode data = response.get("data");
                int limite = Math.min(data.size(), 4);

                for (int i = 0; i < limite; i++) {

                    JsonNode item = data.get(i);

                    String titulo = item.get("title").asText();
                    String artista = item.get("artist").get("name").asText();
                    String albumCover = item.get("album").get("cover_xl").asText();

                    System.out.println(
                            (i + 1) + "- artist: " + artista + " | title: " + titulo + " | albumCover: " + albumCover);
                }

                System.out.println("0- Omitir canción");

                int choice = keyboard.nextInt();
                keyboard.nextLine().trim();

                if (choice > 0 && choice <= limite) {

                    JsonNode itemSelect = data.get(choice - 1);

                    Song song = new Song();

                    song.setArtist(itemSelect.get("artist").get("name").asText());
                    song.setTitle(itemSelect.get("title").asText());
                    song.setAlbum(itemSelect.get("album").get("title").asText());

                    if (itemSelect.has("album") && itemSelect.get("album").hasNonNull("cover_xl")) {
                        song.setCoverURL(itemSelect.get("album").get("cover_xl").asText());
                    }

                    return song;
                }

            }

        } catch (Exception e) {
            System.err.println("Error al consultar en Deezer: " + e.getMessage());
        }

        return null;
    }

    @SuppressWarnings("deprecation")
    public String searchingPreviewUrl(String artist, String title, String album) {
        String url = "https://api.deezer.com/search?q={query}";
        String query = artist + " " + title;

        try {
            JsonNode response = this.restTemplate.getForObject(url, JsonNode.class, query);

            if (response != null && response.has("data") && response.get("data").size() > 0) {

                JsonNode results = response.get("data");
                String bestPreviewUrl = null;

                for (JsonNode item : results) {

                    if (!item.hasNonNull("preview") || item.get("preview").asText().isEmpty()) {
                        continue; // Skip items without a valid preview URL
                    }

                    String apiTitle = item.has("title") ? item.get("title").asText() : "";
                    String apiArtist = (item.has("artist") && item.get("artist").has("name"))
                            ? item.get("artist").get("name").asText() : "";
                    String apiAlbum = (item.has("album") && item.get("album").has("title"))
                            ? item.get("album").get("title").asText() : "";

                    if (isTheSameSong(title, apiTitle) && isTheSameSong(artist, apiArtist)) {

                        if (album != null && isTheSameSong(album, apiAlbum)) {
                            System.out.println("Coincidencia exacta para: " + artist + " - " + title + " (Álbum: " + album + ")");
                            return item.get("preview").asText();
                        }

                        if (bestPreviewUrl == null) {
                            bestPreviewUrl = item.get("preview").asText();
                        }
                    }
                }

                if (bestPreviewUrl != null) {
                    System.out.println("Coincidencia aproximada para: " + artist + " - " + title);
                    return bestPreviewUrl;
                }
            }
        } catch (Exception e) {
            System.err.println("Error al consultar Deezer para " + artist + " - " + title + ": " + e.getMessage());
        }

        return null; // Si no hay resultados o la canción no tiene muestra de audio
    }

    private boolean isTheSameSong(String originalString, String apiString) {
        String cleanOriginal = originalString.toLowerCase().trim();
        String cleanApi = apiString.toLowerCase().trim();

        return cleanApi.contains(cleanOriginal) || cleanOriginal.contains(cleanApi);
    }
}
