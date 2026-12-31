const API_URL = '/api/songs';

let audio = null;
let actualSong = null;

// Variables globales para Webamp y el historial
let webamp = null;
let songsCompleteGlobal = null;
let tracksWebampGlobal = null;
let currentSelectedSong = null;

const SKINS = [
    "skins/skin_01.wsz", "skins/skin_02.wsz", "skins/skin_03.wsz", "skins/skin_04.wsz",
    "skins/skin_05.wsz", "skins/skin_06.wsz", "skins/skin_07.wsz", "skins/skin_08.wsz",
    "skins/skin_09.wsz", "skins/skin_10.wsz", "skins/skin_11.wsz", "skins/skin_12.wsz",
    "skins/skin_13.wsz", "skins/skin_14.wsz", "skins/skin_15.wsz", "skins/skin_16.wsz",
    "skins/skin_17.wsz", "skins/skin_18.wsz", "skins/skin_19.wsz", "skins/skin_20.wsz",
    "skins/skin_21.wsz", "skins/skin_22.wsz", "skins/skin_23.wsz", "skins/skin_24.wsz",
    "skins/skin_25.wsz", "skins/skin_26.wsz", "skins/skin_27.wsz", "skins/skin_28.wsz",
    "skins/skin_29.wsz", "skins/skin_30.wsz", "skins/skin_31.wsz", "skins/skin_32.wsz",
    "skins/skin_33.wsz", "skins/skin_34.wsz"
];

// ============================================================
// FONDO SEGÚN LA CARÁTULA (histograma de color)
// ============================================================
function backgroundFromCover(urlImage) {
    const img = new Image();
    img.crossOrigin = "Anonymous";
    img.src = urlImage;

    img.onload = () => {
        const canvas = document.createElement("canvas");
        const size = 50;
        canvas.width = size;
        canvas.height = size;
        const ctx = canvas.getContext("2d", { willReadFrequently: true });

        ctx.drawImage(img, 0, 0, size, size);

        const data = ctx.getImageData(0, 0, size, size).data;
        const buckets = {};
        const step = 32;

        for (let i = 0; i < data.length; i += 4) {
            const r = data[i];
            const g = data[i + 1];
            const b = data[i + 2];
            const a = data[i + 3];

            if (a < 128) continue;

            const brillo = (r + g + b) / 3;
            if (brillo < 30 || brillo > 230) continue;

            const key = `${Math.floor(r / step)}-${Math.floor(g / step)}-${Math.floor(b / step)}`;
            if (!buckets[key]) buckets[key] = { r: 0, g: 0, b: 0, count: 0 };
            buckets[key].r += r;
            buckets[key].g += g;
            buckets[key].b += b;
            buckets[key].count += 1;
        }

        let mejor = null;
        for (const key in buckets) {
            if (!mejor || buckets[key].count > mejor.count) {
                mejor = buckets[key];
            }
        }

        if (!mejor) {
            document.body.style.background = "#121314";
            return;
        }

        const r = Math.round(mejor.r / mejor.count);
        const g = Math.round(mejor.g / mejor.count);
        const b = Math.round(mejor.b / mejor.count);

        document.body.style.background = `radial-gradient(circle at center, rgb(${r}, ${g}, ${b}) 0%, #0a0a0d 100%)`;
    };

    img.onerror = () => {
        document.body.style.background = "#121314";
    };
}

// ============================================================
// INICIO DE LA APLICACIÓN
// ============================================================
async function startingApp() {
    let song, historial;
    const guardado = localStorage.getItem('dailyRandomSong_data');
    const hoy = new Date().toISOString().split('T')[0];
    let usarCache = false;

    if (guardado) {
        const datos = JSON.parse(guardado);
        if (datos.fecha === hoy) {
            song = datos.song;
            historial = datos.historial;
            usarCache = true;
            console.log("Datos cargados desde caché");
        } else {
            localStorage.removeItem('dailyRandomSong_data');
        }
    }

    if (!usarCache) {
        try {
            const [answerDaily, answerHistory] = await Promise.all([
                fetch(`${API_URL}/daily`, {cache: `no-store`}),
                fetch(`${API_URL}/history`, {cache: `no-store`})
            ]);

            song = await answerDaily.json();

            try {
                historial = await answerHistory.json();
            } catch (error) {
                console.error("No se pudo cargar el historial", error);
                historial = [];
            }

            localStorage.setItem('dailyRandomSong_data', JSON.stringify({ song, historial, fecha: hoy }));
        } catch (error) {
            console.error('Error starting the app:', error);
            return;
        }
    }

    const noDuply = historial.filter(s => s.id !== song.id);
    const songsComplete = [song, ...noDuply];

    songsCompleteGlobal = songsComplete;
    currentSelectedSong = song;

    tracksWebampGlobal = songsComplete.map(s => ({
        metaData: { title: s.title, artist: s.artist },
        url: `${API_URL}/${s.id}/preview`
    }));

    // Pintar datos iniciales
    document.getElementById("song-title-text").textContent = song.title;
    document.getElementById("song-artist-text").textContent = song.artist;
    document.getElementById("song-album-text").textContent = song.album;
    document.getElementById("cover-album").src = song.coverURL;
    document.getElementById("curiosity-text").textContent = song.curiosity;

    backgroundFromCover(song.coverURL);

    initWebamp(songsComplete);
    setupResponsiveWebamp();
    setupPanels();
}

// ============================================================
// WEBAMP
// ============================================================
function initWebamp(songsComplete) {
    const winampContainer = document.getElementById("winamp-container");
    winampContainer.innerHTML = "";

    // Poner la canción seleccionada primero si el usuario eligió una del historial
    const orderedSongs = currentSelectedSong
        ? [currentSelectedSong, ...songsComplete.filter(s => s.id !== currentSelectedSong.id)]
        : songsComplete;

    const tracks = orderedSongs.map(s => ({
        metaData: { title: s.title, artist: s.artist },
        url: `${API_URL}/${s.id}/preview`
    }));

    const randomSkin = SKINS[Math.floor(Math.random() * SKINS.length)];

    webamp = new Webamp({
        initialSkin: { url: randomSkin },
        initialTracks: tracks
    });

    webamp.onTrackDidChange((track) => {
        if (!track || !track.metaData) return;

        const songSelected = orderedSongs.find(s =>
            s.title === track.metaData.title &&
            s.artist === track.metaData.artist
        ) || orderedSongs.find(s =>
            track.url && track.url.includes(`/${s.id}/preview`)
        );

        if (songSelected) {
            currentSelectedSong = songSelected;
            document.getElementById("song-title-text").textContent = songSelected.title;
            document.getElementById("song-artist-text").textContent = songSelected.artist;
            document.getElementById("song-album-text").textContent = songSelected.album;
            document.getElementById("cover-album").src = songSelected.coverURL;
            document.getElementById("curiosity-text").textContent = songSelected.curiosity;
            backgroundFromCover(songSelected.coverURL);
        }
    });

    webamp.renderWhenReady(winampContainer);
}

let lastIsMobile = null;

function setupResponsiveWebamp() {
    const mq = window.matchMedia('(max-width: 768px)');
    lastIsMobile = mq.matches;

    const handleChange = (e) => {
        const isMobile = e.matches;
        if (isMobile === lastIsMobile) return;
        lastIsMobile = isMobile;

        if (webamp) {
            try { webamp.dispose(); } catch (err) {}
            webamp = null;
        }
        setTimeout(() => initWebamp(songsCompleteGlobal), 50);
    };

    if (mq.addEventListener) mq.addEventListener('change', handleChange);
    else mq.addListener(handleChange);
}

// ============================================================
// PANELES (INFO E HISTORIAL)
// ============================================================
function setupPanels() {
    const btnInfo = document.getElementById("btn-info");
    const btnHistory = document.getElementById("btn-history");
    const infoPanel = document.getElementById("info-panel");
    const historyPanel = document.getElementById("history-panel");

    function closeAllPanels() {
        infoPanel.classList.add("hidden");
        historyPanel.classList.add("hidden");
        btnInfo.classList.remove("active");
        btnHistory.classList.remove("active");
    }

    btnInfo.addEventListener("click", (e) => {
        e.stopPropagation();
        const wasOpen = !infoPanel.classList.contains("hidden");
        closeAllPanels();
        if (!wasOpen) {
            infoPanel.classList.remove("hidden");
            btnInfo.classList.add("active");
        }
    });

    btnHistory.addEventListener("click", (e) => {
        e.stopPropagation();
        const wasOpen = !historyPanel.classList.contains("hidden");
        closeAllPanels();
        if (!wasOpen) {
            renderHistoryList();
            historyPanel.classList.remove("hidden");
            btnHistory.classList.add("active");
        }
    });

    document.addEventListener("click", (e) => {
        if (infoPanel.contains(e.target) || historyPanel.contains(e.target)) return;
        closeAllPanels();
    });

    infoPanel.addEventListener("click", (e) => e.stopPropagation());
    historyPanel.addEventListener("click", (e) => e.stopPropagation());
}

// ============================================================
// LISTA DE CANCIONES ANTERIORES
// ============================================================
function renderHistoryList() {
    const list = document.getElementById("history-list");
    list.innerHTML = "";

    if (!songsCompleteGlobal || songsCompleteGlobal.length === 0) {
        list.innerHTML = "<p style='color:#777;'>No hay canciones disponibles.</p>";
        return;
    }

    const sorted = [...songsCompleteGlobal].sort((a, b) => {
        if (!a.date || !b.date) return 0;
        return b.date.localeCompare(a.date);
    });

    sorted.forEach(song => {
        const item = document.createElement("button");
        item.className = "history-item";
        if (currentSelectedSong && song.id === currentSelectedSong.id) {
            item.classList.add("current");
        }

        const dateFormatted = song.date ? formatDate(song.date) : "Sin fecha";

        item.innerHTML = `
            <span class="hist-date">${dateFormatted}</span>
            <span class="hist-song">${song.artist} — ${song.title}</span>
        `;

        item.addEventListener("click", () => {
            loadSongIntoPage(song);
            document.getElementById("history-panel").classList.add("hidden");
            document.getElementById("btn-history").classList.remove("active");
        });

        list.appendChild(item);
    });
}

function formatDate(isoDate) {
    const datePart = isoDate.split("T")[0];
    const [year, month, day] = datePart.split("-");
    const months = ["ene", "feb", "mar", "abr", "may", "jun",
                    "jul", "ago", "sep", "oct", "nov", "dic"];
    return `${parseInt(day)} ${months[parseInt(month) - 1]} ${year}`;
}

// ============================================================
// CARGAR UNA CANCIÓN SELECCIONADA
// ============================================================
function loadSongIntoPage(song) {
    currentSelectedSong = song;

    document.getElementById("song-title-text").textContent = song.title;
    document.getElementById("song-artist-text").textContent = song.artist;
    document.getElementById("song-album-text").textContent = song.album;
    document.getElementById("cover-album").src = song.coverURL;
    document.getElementById("curiosity-text").textContent = song.curiosity;

    backgroundFromCover(song.coverURL);

    // Recrear Webamp con la canción seleccionada primera
    if (webamp) {
        try { webamp.dispose(); } catch (err) {}
        webamp = null;
    }
    setTimeout(() => initWebamp(songsCompleteGlobal), 50);
}

// ============================================================
// ARRANQUE
// ============================================================
document.addEventListener('DOMContentLoaded', startingApp);