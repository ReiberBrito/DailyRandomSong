package com.Advent.Calendar.Service;

import java.util.Scanner;
import com.Advent.Calendar.Model.Song;

public interface SpotifyService {

    Song searchForOptions(String artist, String title, Scanner keyboard);

}
