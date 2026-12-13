package primordium;

import java.util.ArrayList;

import dominio.Audio;
import dominio.Cancion;
import dominio.ListaReproduccion;

/**
 * Define las operaciones que puede realizar la interfaz gráfica.
 */
public interface ISistema {

    boolean agregarAudio(String[] datos);

    ArrayList<Audio> obtenerBiblioteca();

    ArrayList<Audio> buscarAudios(String texto);

    ArrayList<Cancion> obtenerCanciones();

    ArrayList<ListaReproduccion> obtenerPlaylists();

    boolean crearPlaylist(String nombre);

    boolean agregarCancionPlaylist(ListaReproduccion playlist, Cancion cancion);

    boolean reproducirAudio(Audio audio);

    boolean reproducirPlaylist(ListaReproduccion playlist);

    void pausarReanudar();

    void siguiente();

    void anterior();

    void verificarFinAudio();

    void cambiarModo(String nombre);

    void cambiarPreset(String nombre);

    String obtenerModo();

    String obtenerPreset();

    double[] obtenerValoresPreset();

    Audio obtenerAudioActual();

    long obtenerPosicionActual();

    long obtenerDuracionActual();

    boolean estaReproduciendo();

    boolean estaPausado();

    double obtenerDecibelesActuales();

    void actualizarEstadisticasTiempo();

    String[] obtenerEstadisticasWrapped();

    ArrayList<String> obtenerNombresPresets();

    ArrayList<String> obtenerNombresModos();

    String obtenerUltimoError();

    void detenerReproduccion();
}
