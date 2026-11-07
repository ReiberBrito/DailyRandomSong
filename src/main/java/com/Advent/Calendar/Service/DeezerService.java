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
                    if (itemSelect.hasNonNull("preview")) {
                        song.setPreviewURL(itemSelect.get("preview").asText());
                    }

                    return song;
                }

            }

        } catch (Exception e) {
            System.err.println("Error al consultar en Deezer: " + e.getMessage());
        }
        
        return null;
    }

}
