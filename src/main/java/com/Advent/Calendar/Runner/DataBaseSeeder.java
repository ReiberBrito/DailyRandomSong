package com.Advent.Calendar.Runner;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import com.Advent.Calendar.Model.Song;
import com.Advent.Calendar.Service.DeezerService;
import com.Advent.Calendar.Service.SongService;
import com.Advent.Calendar.Service.Impl.SpotifyServiceImpl;

//@Component
public class DataBaseSeeder implements CommandLineRunner {

    private final SongService songService;
    private final DeezerService deezerService;
    private final SpotifyServiceImpl spotifyService;
    private final ApplicationContext context;
    private Scanner keyboard = new Scanner(System.in);

    public DataBaseSeeder(SongService songService, DeezerService deezerService,
            SpotifyServiceImpl spotifyService,
            ApplicationContext context) {
        this.songService = songService;
        this.deezerService = deezerService;
        this.spotifyService = spotifyService;
        this.context = context;
    }

    @Override
    // Método para busqueda general de los metadatos de las canciones desde las API de Deezer y Spotify.
    public void run(String... args) throws Exception {

        ClassPathResource resource = new ClassPathResource("playlist.txt");
        List<String> missingSongsDeezer = new ArrayList<>();
        List<String> missingSongsMain = new ArrayList<>();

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
                    System.out.println("Canción guardada con éxito desde Deezer");
                } else {
                    missingSongsDeezer.add(artist + " - " + title);
                    System.out.println("Canción omitida o sin resultados en Deezer");
                }

                Thread.sleep(300);
            }

            System.out.println("Canciones faltntes: " + missingSongsDeezer.size());
            System.out.println(missingSongsDeezer);
            System.out.println("Buscando canciones faltantes en Spotify...");

            for (String missingSong : missingSongsDeezer) {
                String[] partes = missingSong.split(" - ");

                if (partes.length >= 2) {
                    String artist = partes[0].trim();
                    String title = partes[1].trim();

                    Song song = spotifyService.searchForOptions(artist, title, keyboard);

                    if (song != null) {
                        songService.saveSong(song);
                        System.out.println("Canción guardada con éxito desde Spotify");
                    } else {
                        missingSongsMain.add(artist + " - " + title);
                        System.out.println("Canción omitida o sin resultados en Spotify");
                    }

                    Thread.sleep(300);
                } else {
                    System.out.println("Formato de canción faltante inválido: " + missingSong);
                }
            }

            if (!missingSongsMain.isEmpty()) {
                System.out.println("Canciones faltantes que no se pudieron encontrar en Deezer ni en Spotify: "
                        + missingSongsMain.size());
                for (String missingSong : missingSongsMain) {
                    System.out.println(missingSong);
                }
            } else {
                System.out.println("Se encontraron todas las canciones faltantes en Deezer o Spotify.");
            }

        } catch (Exception e) {
            System.err.println("Error al leer el archivo: " + e.getMessage());
        }

        System.out.println("Proceso de búsqueda y guardado de canciones completado.");
        // System.exit(SpringApplication.exit(context, () -> 0));
    }

}
