const API_URL = 'http://localhost:8080/api/songs';

let audio = null;
let actualSong = null;

const SKINS = [
    "skins/skin_01.wsz",
    "skins/skin_02.wsz",
    "skins/skin_03.wsz",
    "skins/skin_04.wsz",
    "skins/skin_05.wsz",
    "skins/skin_06.wsz",
    "skins/skin_07.wsz",
    "skins/skin_08.wsz",
    "skins/skin_09.wsz",
    "skins/skin_10.wsz",
    "skins/skin_11.wsz",
    "skins/skin_12.wsz",
    "skins/skin_13.wsz",
    "skins/skin_14.wsz",
    "skins/skin_15.wsz",
    "skins/skin_16.wsz",
    "skins/skin_17.wsz",
    "skins/skin_18.wsz",
    "skins/skin_19.wsz",
    "skins/skin_20.wsz",
    "skins/skin_21.wsz",
    "skins/skin_22.wsz",
    "skins/skin_23.wsz",
    "skins/skin_24.wsz",
    "skins/skin_25.wsz",
    "skins/skin_26.wsz",
    "skins/skin_27.wsz",
    "skins/skin_28.wsz",
    "skins/skin_29.wsz",
    "skins/skin_30.wsz",
    "skins/skin_31.wsz",
    "skins/skin_32.wsz",
    "skins/skin_33.wsz",
    "skins/skin_34.wsz"
];

function backgroundFromCover(urlImage) {
    const img = new Image();
    img.crossOrigin = "Anonymous";
    img.src = urlImage;

    img.onload = () => {
        const canvas = document.createElement("canvas");
        canvas.width = 1;
        canvas.height = 1;
        const ctx = canvas.getContext("2d");

        ctx.drawImage(img, 0, 0, 1, 1);

        const [r, g, b] = ctx.getImageData(0, 0, 1, 1).data;

        document.body.style.background = `radial-gradient(circle at center, rgb(${r}, ${g}, ${b}) 0%, #0a0a0d 100%)`;
    };

    img.onerror = () => {
        document.body.style.background = "#121314";
    }
}

async function startingApp() {

    try {
        const [answerDaily, answerHistory] = await Promise.all([
            fetch(`${API_URL}/daily`),
            fetch(`${API_URL}/history`)
        ])

        const song = await answerDaily.json();
        let historial = [];

        try {
            historial = await answerHistory.json();
        } catch (error) {
            console.error("No se pudo cargar el historial o está vacío", error);
        }

        const noDuply = historial.filter(s => s.id !== song.id);
        const songsComplete = [song, ...noDuply];

        const tracksWebamp = songsComplete.map(song => ({
            metaData: {
                title: song.title,
                artist: song.artist
            },
            url: `${API_URL}/${song.id}/preview`
        }));

        document.getElementById("song-title-text").textContent = song.title;
        document.getElementById("song-artist-text").textContent = `${song.artist}`;
        document.getElementById("song-album-text").textContent = `${song.album}`;
        document.getElementById("cover-album").src = song.coverURL;
        document.getElementById("curiosity-text").textContent = song.curiosity;

        backgroundFromCover(song.coverURL);

        const randomSkin = SKINS[Math.floor(Math.random() * SKINS.length)];

        const webamp = new Webamp({
            initialSkin: {
                url: randomSkin
            },
            initialTracks: tracksWebamp
        });

        webamp.onTrackDidChange((track) => {

            if (!track || !track.metaData) return;

            const songSelected = songsComplete.find(s =>
                s.title === track.metaData.title &&
                s.artist === track.metaData.artist) || songsComplete.find(s =>
                    track.url && track.url.includes(`/${s.id}/preview`)
                );

            if (songSelected) {
                document.getElementById("song-title-text").textContent = songSelected.title;
                document.getElementById("song-artist-text").textContent = `${songSelected.artist}`;
                document.getElementById("song-album-text").textContent = `${songSelected.album}`;
                document.getElementById("cover-album").src = songSelected.coverURL;
                document.getElementById("curiosity-text").textContent = songSelected.curiosity;

                backgroundFromCover(songSelected.coverURL);
            }

        });

        const winampContainer = document.getElementById("winamp-container");
        webamp.renderWhenReady(winampContainer);

    } catch (error) {
        console.error('Error starting the app:', error);
    }
}

window.onload = startingApp();