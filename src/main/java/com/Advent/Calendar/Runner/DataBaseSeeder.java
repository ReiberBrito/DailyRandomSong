package com.Advent.Calendar.Runner;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import com.Advent.Calendar.Model.Song;
import com.Advent.Calendar.Service.DeezerService;
import com.Advent.Calendar.Service.SongService;

//@Component
public class DataBaseSeeder implements CommandLineRunner {

    private final SongService songService;
    private final DeezerService deezerService;
    private Scanner keyboard = new Scanner(System.in);

    public DataBaseSeeder(SongService songService, DeezerService deezerService) {
        this.songService = songService;
        this.deezerService = deezerService;
    }

    @Override
    public void run(String... args) throws Exception {

        ClassPathResource resource = new ClassPathResource("playlist.txt");
        List <String> missingSongs = new ArrayList<>();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {

                String linea;

                while ((linea = reader.readLine()) != null) {

                    linea = linea.trim();

                    if (linea.isEmpty() || !linea.contains(" - ")) {
                        continue;
                    }

                    String[] partes = linea.split(" - ");
                    String artist = partes[0].trim();
                    String title = partes[1].trim();

                    if (songService.existsByArtistAndTitle(artist, title)) {
                        System.out.println("Omitiendo: Artista: " + artist + " | Canción: " + title);
                        continue;
                    } else {
                        System.out.println("Buscando: Artista: " + artist + " | Canción: " + title);
                    }

                    Song song = deezerService.searchForOptions(artist, title, keyboard);

                    if (song != null) {
                        songService.saveSong(song);
                        System.out.println("Canción guardada con éxito");
                    } else {
                        missingSongs.add(artist + " - " + title);
                        System.out.println("Canción omitida o sin resultados");
                    }

                    Thread.sleep(300);

                }

                System.out.println("Canciones faltntes: " + missingSongs.size());
                System.out.println(missingSongs);

            } catch (Exception e) {
                System.err.println("Error al leer el archivo: " + e.getMessage());
            }

    }
}
