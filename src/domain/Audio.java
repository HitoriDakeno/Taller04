package domain;


import java.io.File;
import java.io.IOException;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;

import visitor.VisitorAudio;

/**
 * Clase abstracta que representa cualquier audio reproducible.
 */
public abstract class Audio {

    private String titulo;
    private String rutaSonido;
    private String rutaPortada;
    private long duracion;

    /**
     * Constructor de Audio.
     */
    public Audio(String titulo, String rutaSonido,String rutaPortada) {

        this.titulo = titulo;
        this.rutaSonido = rutaSonido;
        this.rutaPortada = rutaPortada;

        duracion = calcularDuracion();
    }

    /**
     * Calcula la duración del archivo en milisegundos.
     */
    private long calcularDuracion() {

        AudioInputStream entrada = null;

        try {

            entrada = AudioSystem.getAudioInputStream(new File(rutaSonido)
            );

            long frames = entrada.getFrameLength();

            float frecuencia = entrada.getFormat().getFrameRate();

            if (frames > 0 && frecuencia > 0) {

                return (long) (frames * 1000.0 / frecuencia
                );
            }

        } catch (Exception e) {

            // Se permite cargar el audio aunque no se pueda
            // determinar su duración.

        } finally {

            if (entrada != null) {

                try {
                    entrada.close();

                } catch (IOException e) {
                    // El flujo ya no se necesita.
                }
            }
        }

        return 0;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getRutaSonido() {
        return rutaSonido;
    }

    public String getRutaPortada() {
        return rutaPortada;
    }

    public long getDuracion() {
        return duracion;
    }

    /**
     * Devuelve información adicional según el tipo de audio.
     */
    public abstract String getInformacionSecundaria();

    /**
     * Acepta un visitante para procesar el audio.
     */
    public abstract void aceptar(VisitorAudio visitor);

    @Override
    public String toString() {

        return getTitulo() + " - "+ getInformacionSecundaria();
    }
}