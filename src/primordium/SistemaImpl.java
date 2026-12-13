package primordium;

import java.util.ArrayList;

import domain.Audio;
import domain.AudioFactory;
import domain.Cancion;
import domain.EcualizadorFactory;
import domain.EpisodioPodcast;
import domain.ListaReproduccion;
import domain.Podcast;
import strategy.EcualizadorStrategy;
import strategy.EstrategiaReproduccion;
import strategy.ReproduccionAleatoria;
import strategy.ReproduccionNormal;
import strategy.ReproduccionPorDuracion;

import visitor.VisitorEstadisticas;

/**
 * Implementa las operaciones del sistema SPOOtify.
 * Utiliza el patrón Singleton.
 */
public class SistemaImpl implements ISistema {

    private static SistemaImpl instancia;

    private ArrayList<Audio> biblioteca;
    private ArrayList<Cancion> canciones;
    private ArrayList<Podcast> podcasts;
    private ArrayList<ListaReproduccion> playlists;

    private ArrayList<EcualizadorStrategy> presets;
    private ArrayList<EstrategiaReproduccion> modos;

    private EcualizadorStrategy presetActual;
    private EstrategiaReproduccion modoActual;

    private ReproductorAudio reproductor;

    private Estadisticas estadisticas;

    private ArrayList<Cancion> colaCanciones;

    private int indiceCola;

    private boolean playlistActiva;

    private Podcast podcastActual;

    private int indiceEpisodio;

    private Audio audioContabilizado;

    private long ultimaPosicion;

    /**
     * Constructor privado para implementar Singleton.
     */
    private SistemaImpl() {

        biblioteca = new ArrayList<Audio>();

        canciones = new ArrayList<Cancion>();

        podcasts = new ArrayList<Podcast>();

        playlists = new ArrayList<ListaReproduccion>();

        presets = EcualizadorFactory.crearPresets();

        modos = new ArrayList<EstrategiaReproduccion>();

        modos.add(new ReproduccionNormal());

        modos.add(new ReproduccionAleatoria());

        modos.add(new ReproduccionPorDuracion());

        presetActual = presets.get(0);

        modoActual = modos.get(0);

        reproductor = new ReproductorAudio();

        estadisticas = new Estadisticas();

        colaCanciones = new ArrayList<Cancion>();

        indiceCola = -1;

        playlistActiva = false;

        podcastActual = null;

        indiceEpisodio = -1;

        audioContabilizado = null;

        ultimaPosicion = 0;
    }

    /**
     * Devuelve la única instancia del sistema.
     */
    public static SistemaImpl getInstancia() {

        if (instancia == null) {

            instancia = new SistemaImpl();
        }

        return instancia;
    }

    /**
     * Recibe los campos de una línea y crea el audio mediante Factory.
     */
    @Override
    public boolean agregarAudio(String[] datos) {

        Audio audio = AudioFactory.crearAudio(datos, podcasts);

        if (audio == null) {
            return false;
        }

        biblioteca.add(audio);

        if (audio instanceof Cancion) {

            canciones.add((Cancion) audio);
        }

        return true;
    }

    @Override
    public ArrayList<Audio> obtenerBiblioteca() {

        return new ArrayList<Audio>(biblioteca);
    }

    @Override
    public ArrayList<Cancion> obtenerCanciones() {

        return new ArrayList<Cancion>(canciones);
    }

    @Override
    public ArrayList<ListaReproduccion> obtenerPlaylists() {

        return new ArrayList<ListaReproduccion>(playlists);
    }

    /**
     * Busca por título, artista, género o nombre del podcast.
     */
    @Override
    public ArrayList<Audio> buscarAudios(String texto) {

        ArrayList<Audio> encontrados =
                new ArrayList<Audio>();

        String filtro = "";

        if (texto != null) {
            filtro = texto.toLowerCase();
        }

        for (int i = 0; i < biblioteca.size(); i++) {

            Audio audio = biblioteca.get(i);

            String datos = (
                    audio.getTitulo()
                    + " "
                    + audio.getInformacionSecundaria()
            ).toLowerCase();

            if (filtro.length() == 0
                    || datos.indexOf(filtro) >= 0) {

                encontrados.add(audio);
            }
        }

        return encontrados;
    }

    /**
     * Comprueba que un nombre tenga al menos un carácter
     * distinto de espacio o tabulación.
     */
    private boolean tieneCaracter(String texto) {

        for (int i = 0; i < texto.length(); i++) {

            char caracter = texto.charAt(i);

            if (caracter != ' ' && caracter != '\t') {
                return true;
            }
        }

        return false;
    }

    /**
     * Crea una playlist si su nombre es válido y no está repetido.
     */
    @Override
    public boolean crearPlaylist(String nombre) {

        if (nombre == null) {
            return false;
        }

        if (nombre.length() == 0
                || !tieneCaracter(nombre)
                || nombre.indexOf(';') >= 0) {

            return false;
        }

        for (int i = 0; i < playlists.size(); i++) {

            if (playlists.get(i).getNombre()
                    .equalsIgnoreCase(nombre)) {

                return false;
            }
        }

        playlists.add(new ListaReproduccion(nombre));

        return true;
    }

    /**
     * Agrega una canción a una playlist perteneciente al sistema.
     */
    @Override
    public boolean agregarCancionPlaylist(
            ListaReproduccion playlist,
            Cancion cancion) {

        if (playlist == null || cancion == null) {
            return false;
        }

        boolean playlistEncontrada = false;

        boolean cancionEncontrada = false;

        for (int i = 0; i < playlists.size(); i++) {

            if (playlists.get(i) == playlist) {

                playlistEncontrada = true;

                break;
            }
        }

        for (int i = 0; i < canciones.size(); i++) {

            if (canciones.get(i) == cancion) {

                cancionEncontrada = true;

                break;
            }
        }

        if (!playlistEncontrada || !cancionEncontrada) {
            return false;
        }

        return playlist.agregarCancion(cancion);
    }

    /**
     * Comprueba si un audio pertenece a la biblioteca.
     */
    private boolean contieneAudio(Audio audio) {

        for (int i = 0; i < biblioteca.size(); i++) {

            if (biblioteca.get(i) == audio) {
                return true;
            }
        }

        return false;
    }

    /**
     * Busca una canción por referencia dentro de una lista.
     */
    private int buscarCancion(
            Cancion cancion,
            ArrayList<Cancion> lista) {

        for (int i = 0; i < lista.size(); i++) {

            if (lista.get(i) == cancion) {
                return i;
            }
        }

        return -1;
    }

    /**
     * Reproduce un audio seleccionado desde la biblioteca.
     */
    @Override
    public boolean reproducirAudio(Audio audio) {

        if (audio == null || !contieneAudio(audio)) {
            return false;
        }

        playlistActiva = false;

        podcastActual = null;

        indiceEpisodio = -1;

        if (audio instanceof Cancion) {

            // Desde biblioteca se conserva el orden original.

            colaCanciones =
                    new ArrayList<Cancion>(canciones);

            indiceCola = buscarCancion(
                    (Cancion) audio,
                    colaCanciones
            );

        } else if (audio instanceof EpisodioPodcast) {

            EpisodioPodcast episodio =
                    (EpisodioPodcast) audio;

            podcastActual = episodio.getPodcast();

            colaCanciones.clear();

            indiceCola = -1;

            ArrayList<EpisodioPodcast> episodios =
                    podcastActual.getEpisodios();

            for (int i = 0; i < episodios.size(); i++) {

                if (episodios.get(i) == episodio) {

                    indiceEpisodio = i;

                    break;
                }
            }
        }

        return iniciarAudio(audio);
    }

    /**
     * Reproduce las canciones de una playlist utilizando Strategy.
     */
    @Override
    public boolean reproducirPlaylist(ListaReproduccion playlist) {

        if (playlist == null
                || playlist.getCanciones().size() == 0) {

            return false;
        }

        boolean encontrada = false;

        for (int i = 0; i < playlists.size(); i++) {

            if (playlists.get(i) == playlist) {

                encontrada = true;

                break;
            }
        }

        if (!encontrada) {
            return false;
        }

        playlistActiva = true;

        podcastActual = null;

        indiceEpisodio = -1;

        colaCanciones = modoActual.ordenar(
                playlist.getCanciones()
        );

        indiceCola = 0;

        return iniciarAudio(colaCanciones.get(0));
    }

    /**
     * Inicia una canción o episodio y registra su reproducción.
     */
    private boolean iniciarAudio(Audio audio) {

        actualizarEstadisticasTiempo();

        boolean correcto = reproductor.reproducir(
                audio,
                presetActual
        );

        if (correcto) {

            estadisticas.registrarReproduccion(audio);

            audioContabilizado = audio;

            ultimaPosicion = 0;

        } else {

            audioContabilizado = null;

            ultimaPosicion = 0;
        }

        return correcto;
    }

    /**
     * Avanza o retrocede dentro del podcast actual.
     */
    private void avanzarPodcast(int cantidad) {

        if (podcastActual == null) {
            return;
        }

        ArrayList<EpisodioPodcast> episodios =
                podcastActual.getEpisodios();

        if (episodios.size() == 0) {
            return;
        }

        indiceEpisodio = indiceEpisodio + cantidad;

        if (indiceEpisodio >= episodios.size()) {
            indiceEpisodio = 0;
        }

        if (indiceEpisodio < 0) {
            indiceEpisodio = episodios.size() - 1;
        }

        iniciarAudio(episodios.get(indiceEpisodio));
    }

    /**
     * Detecta cuando termina un audio y pasa al siguiente.
     */
    @Override
    public void verificarFinAudio() {

        if (!reproductor.termino()) {
            return;
        }

        actualizarEstadisticasTiempo();

        Audio actual = reproductor.getAudioActual();

        if (actual instanceof EpisodioPodcast) {

            // Los episodios se reproducen en ciclo.

            avanzarPodcast(1);

        } else if (indiceCola >= 0
                && indiceCola + 1 < colaCanciones.size()) {

            indiceCola++;

            iniciarAudio(colaCanciones.get(indiceCola));

        } else {

            reproductor.detener();

            audioContabilizado = null;

            ultimaPosicion = 0;
        }
    }

    /**
     * Pausa o reanuda la reproducción.
     */
    @Override
    public void pausarReanudar() {

        actualizarEstadisticasTiempo();

        reproductor.pausarReanudar();

        ultimaPosicion = reproductor.obtenerPosicion();
    }

    /**
     * Avanza a la siguiente canción o episodio.
     */
    @Override
    public void siguiente() {

        Audio actual = reproductor.getAudioActual();

        if (actual == null) {
            return;
        }

        actualizarEstadisticasTiempo();

        if (actual instanceof Cancion) {

            // Registrar salto si todavía no ha terminado.

            if (reproductor.obtenerPosicion()
                    < reproductor.obtenerDuracion() - 250) {

                estadisticas.registrarSalto(actual);
            }

            if (indiceCola >= 0
                    && indiceCola + 1 < colaCanciones.size()) {

                indiceCola++;

                iniciarAudio(colaCanciones.get(indiceCola));

            } else {

                reproductor.detener();

                audioContabilizado = null;

                ultimaPosicion = 0;
            }

        } else {

            avanzarPodcast(1);
        }
    }

    /**
     * Retrocede a la canción o episodio anterior.
     */
    @Override
    public void anterior() {

        Audio actual = reproductor.getAudioActual();

        if (actual == null) {
            return;
        }

        actualizarEstadisticasTiempo();

        if (actual instanceof Cancion) {

            if (indiceCola > 0) {

                indiceCola--;

                iniciarAudio(colaCanciones.get(indiceCola));

            } else {

                iniciarAudio(actual);
            }

        } else {

            avanzarPodcast(-1);
        }
    }

    /**
     * Cambia el modo de reproducción.
     * Solo reorganiza las canciones pendientes de una playlist.
     */
    @Override
    public void cambiarModo(String nombre) {

        if (nombre == null) {
            return;
        }

        EstrategiaReproduccion nuevoModo = null;

        for (int i = 0; i < modos.size(); i++) {

            if (modos.get(i).getNombre().equals(nombre)) {

                nuevoModo = modos.get(i);

                break;
            }
        }

        if (nuevoModo == null) {
            return;
        }

        modoActual = nuevoModo;

        if (!playlistActiva || indiceCola < 0
                || indiceCola + 1 >= colaCanciones.size()) {

            return;
        }

        ArrayList<Cancion> anteriores =
                new ArrayList<Cancion>();

        ArrayList<Cancion> pendientes =
                new ArrayList<Cancion>();

        for (int i = 0; i <= indiceCola; i++) {

            anteriores.add(colaCanciones.get(i));
        }

        for (int i = indiceCola + 1;
                i < colaCanciones.size(); i++) {

            pendientes.add(colaCanciones.get(i));
        }

        ArrayList<Cancion> ordenadas =
                modoActual.ordenar(pendientes);

        for (int i = 0; i < ordenadas.size(); i++) {

            anteriores.add(ordenadas.get(i));
        }

        colaCanciones = anteriores;
    }

    /**
     * Cambia el ecualizador sin reiniciar la posición del audio.
     */
    @Override
    public void cambiarPreset(String nombre) {

        if (nombre == null) {
            return;
        }

        for (int i = 0; i < presets.size(); i++) {

            if (presets.get(i).getNombre().equals(nombre)) {

                actualizarEstadisticasTiempo();

                presetActual = presets.get(i);

                reproductor.cambiarEcualizador(presetActual);

                ultimaPosicion = reproductor.obtenerPosicion();

                break;
            }
        }
    }

    @Override
    public String obtenerModo() {
        return modoActual.getNombre();
    }

    @Override
    public String obtenerPreset() {
        return presetActual.getNombre();
    }

    /**
     * Devuelve los tres multiplicadores del preset actual.
     */
    @Override
    public double[] obtenerValoresPreset() {

        double[] valores = new double[3];

        valores[0] = presetActual.getGraves();

        valores[1] = presetActual.getMedios();

        valores[2] = presetActual.getAgudos();

        return valores;
    }

    @Override
    public Audio obtenerAudioActual() {
        return reproductor.getAudioActual();
    }

    @Override
    public long obtenerPosicionActual() {
        return reproductor.obtenerPosicion();
    }

    @Override
    public long obtenerDuracionActual() {
        return reproductor.obtenerDuracion();
    }

    @Override
    public boolean estaReproduciendo() {
        return reproductor.estaReproduciendo();
    }

    @Override
    public boolean estaPausado() {
        return reproductor.estaPausado();
    }

    @Override
    public double obtenerDecibelesActuales() {
        return reproductor.obtenerDecibeles();
    }

    /**
     * Acumula el tiempo reproducido desde la última actualización.
     */
    @Override
    public void actualizarEstadisticasTiempo() {

        Audio actual = reproductor.getAudioActual();

        if (actual == null) {

            audioContabilizado = null;

            ultimaPosicion = 0;

            return;
        }

        long posicion = reproductor.obtenerPosicion();

        if (actual != audioContabilizado) {

            audioContabilizado = actual;

            ultimaPosicion = posicion;

        } else {

            if (posicion > ultimaPosicion) {

                estadisticas.sumarTiempo(
                        actual,
                        posicion - ultimaPosicion
                );
            }

            ultimaPosicion = posicion;
        }
    }

    /**
     * Calcula y devuelve las cinco estadísticas de Wrapped.
     */
    @Override
    public String[] obtenerEstadisticasWrapped() {

        VisitorEstadisticas visitor =
                new VisitorEstadisticas(estadisticas);

        // Se visita la biblioteca en su orden original.
        // Así, en los empates se mantiene el primer audio.

        for (int i = 0; i < biblioteca.size(); i++) {

            biblioteca.get(i).aceptar(visitor);
        }

        String[] resultado = new String[5];

        resultado[0] = String.format(
                "%.2f",
                estadisticas.obtenerTiempoTotal() / 60000.0
        );

        resultado[1] = visitor.obtenerMasEscuchada();

        resultado[2] = visitor.obtenerMasSaltada();

        resultado[3] = visitor.obtenerArtistaMasEscuchado();

        resultado[4] = String.valueOf(
                visitor.getCancionesDistintas()
        );

        return resultado;
    }

    /**
     * Devuelve los nombres de los presets.
     */
    @Override
    public ArrayList<String> obtenerNombresPresets() {

        ArrayList<String> nombres =
                new ArrayList<String>();

        for (int i = 0; i < presets.size(); i++) {

            nombres.add(presets.get(i).getNombre());
        }

        return nombres;
    }

    /**
     * Devuelve los nombres de los modos de reproducción.
     */
    @Override
    public ArrayList<String> obtenerNombresModos() {

        ArrayList<String> nombres =
                new ArrayList<String>();

        for (int i = 0; i < modos.size(); i++) {

            nombres.add(modos.get(i).getNombre());
        }

        return nombres;
    }

    @Override
    public String obtenerUltimoError() {
        return reproductor.obtenerUltimoError();
    }

    /**
     * Detiene el reproductor y libera sus recursos.
     */
    @Override
    public void detenerReproduccion() {

        actualizarEstadisticasTiempo();

        reproductor.detener();

        audioContabilizado = null;

        ultimaPosicion = 0;
    }
}

