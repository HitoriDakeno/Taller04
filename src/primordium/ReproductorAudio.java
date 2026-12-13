package primordium;

import java.io.File;
import java.io.IOException;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

import domain.Audio;

import strategy.EcualizadorStrategy;

/**
 * Controla la reproducción y procesamiento de los archivos de sonido.
 */
public class ReproductorAudio {

    private Clip clip;

    private Audio audioActual;

    private AudioFormat formato;

    private byte[] datosOriginales;

    private byte[] datosProcesados;

    private EcualizadorStrategy ecualizador;

    private boolean pausado;

    private String ultimoError;

    /**
     * Construye el reproductor sin un audio cargado.
     */
    public ReproductorAudio() {

        clip = null;

        audioActual = null;

        formato = null;

        datosOriginales = null;

        datosProcesados = null;

        ecualizador = null;

        pausado = true;

        ultimoError = null;
    }

    /**
     * Carga y reproduce un audio.
     */
    public boolean reproducir(
            Audio audio,
            EcualizadorStrategy preset) {

        if (audio == null) {

            ultimoError = "No se seleccionó ningún audio.";

            return false;
        }

        cerrarClip();

        audioActual = null;

        formato = null;

        datosOriginales = null;

        datosProcesados = null;

        ecualizador = preset;

        pausado = true;

        ultimoError = null;

        AudioInputStream entrada = null;

        try {

            File archivo = new File(audio.getRutaSonido());

            entrada = AudioSystem.getAudioInputStream(archivo);

            formato = entrada.getFormat();

            // Leer directamente todos los bytes del WAV.

            datosOriginales = entrada.readAllBytes();

            if (datosOriginales.length == 0) {

                throw new IOException("El archivo de audio está vacío.");
            }

            audioActual = audio;

            aplicarEcualizador();

            clip = AudioSystem.getClip();

            clip.open(formato,datosProcesados,0,datosProcesados.length);

            clip.start();

            pausado = false;

            return true;

        } catch (Exception e) {

            ultimoError = "No se pudo reproducir "+ audio.getTitulo() + ". Revise el archivo y su formato.";

            cerrarClip();

            audioActual = null;

            formato = null;

            datosOriginales = null;

            datosProcesados = null;

            pausado = true;

            return false;

        } finally {

            if (entrada != null) {

                try {
                    entrada.close();

                } catch (IOException e) {
                    // El archivo ya no se necesita.
                }
            }
        }
    }

    /**
     * Copia un arreglo de bytes.
     */
    private byte[] copiarDatos(byte[] originales) {

        byte[] copia = new byte[originales.length];

        for (int i = 0; i < originales.length; i++) {
            copia[i] = originales[i];
        }

        return copia;
    }

    /**
     * Procesa el audio original con el preset actual.
     */
    private void aplicarEcualizador() {

        if (datosOriginales == null) {

            datosProcesados = null;

        } else if (ecualizador == null) {

            datosProcesados = copiarDatos(datosOriginales);

        } else {

            datosProcesados = ecualizador.procesar(datosOriginales, formato);
        }
    }

    /**
     * Cambia el preset conservando la posición actual.
     */
    public void cambiarEcualizador(EcualizadorStrategy nuevo) {

        if (nuevo == null) {
            return;
        }

        ecualizador = nuevo;

        if (clip == null || datosOriginales == null) {
            return;
        }

        long posicion = clip.getMicrosecondPosition();

        boolean estabaReproduciendo = clip.isRunning() && !pausado;

        try {

            clip.stop();

            clip.close();

            clip = null;

            aplicarEcualizador();

            clip = AudioSystem.getClip();

            clip.open(formato, datosProcesados,0, datosProcesados.length
            );

            long duracion = clip.getMicrosecondLength();

            if (posicion >= duracion && duracion > 1000) {
                posicion = duracion - 1000;
            }

            if (posicion < 0) {
                posicion = 0;
            }

            clip.setMicrosecondPosition(posicion);

            pausado = !estabaReproduciendo;

            if (estabaReproduciendo) {
                clip.start();
            }

            ultimoError = null;

        } catch (Exception e) {

            ultimoError = "No se pudo cambiar el preset del ecualizador.";

            cerrarClip();

            pausado = true;
        }
    }

    /**
     * Pausa o reanuda el audio actual.
     */
    public void pausarReanudar() {

        if (clip == null) {
            return;
        }

        if (clip.isRunning()) {

            clip.stop();

            pausado = true;

        } else if (pausado) {

            if (clip.getMicrosecondPosition() >= clip.getMicrosecondLength()) {

                clip.setFramePosition(0);
            }

            clip.start();

            pausado = false;
        }
    }

    /**
     * Indica si el audio terminó naturalmente.
     */
    public boolean termino() {

        if (clip == null || pausado) {
            return false;
        }

        long duracion = clip.getMicrosecondLength();

        long posicion = clip.getMicrosecondPosition();

        return duracion > 0 && !clip.isRunning() && posicion >= duracion - 10000;
    }

    /**
     * Detiene el audio y libera el Clip.
     */
    public void detener() {

        cerrarClip();

        audioActual = null;

        formato = null;

        datosOriginales = null;

        datosProcesados = null;

        pausado = true;
    }

    /**
     * Cierra el Clip actual.
     */
    private void cerrarClip() {

        if (clip != null) {

            try {

                clip.stop();

                clip.close();

            } catch (Exception e) {

                // El Clip puede estar cerrado anteriormente.
            }
        }

        clip = null;
    }

    public Audio getAudioActual() {
        return audioActual;
    }

    public boolean estaReproduciendo() {

        return clip != null  && clip.isRunning() && !pausado;
    }

    public boolean estaPausado() {
        return clip != null && pausado;
    }

    /**
     * Devuelve la posición actual en milisegundos.
     */
    public long obtenerPosicion() {

        if (clip == null) {
            return 0;
        }

        return clip.getMicrosecondPosition() / 1000;
    }

    /**
     * Devuelve la duración del audio en milisegundos.
     */
    public long obtenerDuracion() {

        if (clip == null) {
            return 0;
        }

        return clip.getMicrosecondLength() / 1000;
    }

    /**
     * Calcula los decibeles de una ventana de 30 ms.
     */
    public double obtenerDecibeles() {

        if (clip == null || datosProcesados == null || formato == null) {

            return -60;
        }

        if (formato.getSampleSizeInBits() != 16 || formato.isBigEndian() || formato.getChannels() < 1 || formato.getChannels() > 2
                || formato.getFrameSize() != formato.getChannels() * 2
                || !formato.getEncoding().equals(
                AudioFormat.Encoding.PCM_SIGNED)) {

            return -60;
        }

        int frameActual = clip.getFramePosition();

        int tamañoFrame = formato.getFrameSize();

        int totalFrames = datosProcesados.length / tamañoFrame;

        if (frameActual >= totalFrames) {
            return -60;
        }

        int framesVentana = (int) (formato.getSampleRate() * 0.03
        );

        if (framesVentana < 1) {
            framesVentana = 1;
        }

        int fin = frameActual + framesVentana;

        if (fin > totalFrames) {
            fin = totalFrames;
        }

        double suma = 0;

        int cantidad = 0;

        for (int frame = frameActual; frame < fin; frame++) {

            int inicio = frame * tamañoFrame;

            for (int canal = 0;canal < formato.getChannels(); canal++) {

                int indice = inicio + canal * 2;

                short muestra = (short) (((datosProcesados[indice + 1] & 0xFF) << 8) | (datosProcesados[indice] & 0xFF));

                suma = suma + muestra * (double) muestra;

                cantidad++;
            }
        }

        if (cantidad == 0) {
            return -60;
        }

        double rms = Math.sqrt(suma / cantidad);

        if (rms <= 0) {
            return -60;
        }

        double decibeles = 20 * Math.log10(rms / 32768.0);

        if (decibeles < -60) {
            decibeles = -60;
        }

        if (decibeles > 0) {
            decibeles = 0;
        }

        return decibeles;
    }

    public String obtenerUltimoError() {
        return ultimoError;
    }
}