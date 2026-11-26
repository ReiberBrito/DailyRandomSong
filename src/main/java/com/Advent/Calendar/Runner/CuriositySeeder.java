package com.Advent.Calendar.Runner;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.context.ApplicationContext;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import com.Advent.Calendar.Model.Curiosity;
import com.Advent.Calendar.Model.Song;
import com.Advent.Calendar.Repository.CuriosityRepository;
import com.Advent.Calendar.Repository.SongRepository;

//@Component
public class CuriositySeeder implements CommandLineRunner {

    private final SongRepository songRepository;
    private final CuriosityRepository curiosityRepository;
    private final ApplicationContext context;

    public CuriositySeeder(SongRepository songRepository, CuriosityRepository curiosityRepository, ApplicationContext context) {
        this.songRepository = songRepository;
        this.curiosityRepository = curiosityRepository;
        this.context = context;
    }

    @Override
    public void run(String... args) throws Exception {

        ClassPathResource resource = new ClassPathResource("curiosities.txt");
        List<String> missingSongs = new java.util.ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {

            String content;

            while ((content = reader.readLine()) != null) {

                content = content.trim();

                if (content.isEmpty() || !content.contains(":")) {
                    continue;
                }

                String[] partes = content.split(":", 2);
                String songString = partes[0].trim();
                String curiosity = partes[1].trim();

                String[] subParts = partes[0].split(" - ", 2);
                String name = subParts[0].trim();
                String title = subParts[1].trim();

                Song song = songRepository.findByArtistIgnoreCaseAndTitleContainingIgnoreCase(name, title);

                if (song != null) {

                    if (curiosityRepository.existsBySong(song)) {
                        System.out.println("La canción ya posee una curiosidad asociada.");
                        continue;
                    } else {
                        Curiosity curiosityEntity = new Curiosity();
                        curiosityEntity.setCuriosity(curiosity);
                        curiosityEntity.setSong(song);
                        curiosityRepository.save(curiosityEntity);
                        System.out.println("Curiosidad agregada correctamente.");
                    }

                } else {
                    missingSongs.add(songString);
                    System.out.println("La canción no existe en la base de datos: " + songString);
                    continue;
                }
            }

        } catch (Exception e) {
            System.err.println("Error al leer el archivo: " + e.getMessage());
        }

        System.out.println("Canciones faltantes: " + missingSongs.size());
        System.out.println(missingSongs);
        System.out.println("Proceso de asociación de curiosidades finalizado.");
        //System.exit(SpringApplication.exit(context, () -> 0));

    }

}
