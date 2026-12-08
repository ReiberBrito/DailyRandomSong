const API_URL = 'http://localhost:8080/api/songs';

let audio = null;
let actualSong = null;

async function fetchSongs() {
    try {
        const answer = await fetch(`${API_URL}/daily`);
        const song = await answer.json();

        actualSong = song.id;

        document.getElementById("song-title").textContent = song.title;
        document.getElementById("song-artist").textContent = song.artist;
        document.getElementById("song-album").textContent = song.album;
        document.getElementById("cover-album").src = song.coverURL;
        document.getElementById("curiosity-text").textContent = song.curiosity;
    } catch (error) {
        console.error('Error fetching songs:', error);
        document.getElementById("song-title").textContent = "Error fetching song data";
    }
}

function playButton() {

    const btnPlay = document.getElementById("btn-play");

    if (!audio) {
        const previewURL = `${API_URL}/${actualSong}/preview`;
        audio = new Audio(previewURL);

        audio.onerror = () => {
            console.warn("Esta canción no cuenta con una preview disponible.");
            btnPlay.textContent = "Preview no disponible";
            btnPlay.disabled = true;
            alert("Esta canción no cuenta con una preview disponible. Le invitamos a escucharla en su plataforma de streaming preferida.");
        };
    }

    if (audio.paused) {
        audio.play().then(() => {
            btnPlay.textContent = "Pause";
        }).catch((error) => {
            console.error("No se pudo iniciar la reproducción:", error);
            alert("No se pudo reproducir la preview de la canción. Por favor, vuelvalo a intentar.");
        });
        
    } else {
        audio.pause();
        btnPlay.textContent = "Play";
    }
}

window.onload = () => {
    fetchSongs();

    const btnPlay = document.getElementById("btn-play");
    btnPlay.addEventListener("click", playButton);
};