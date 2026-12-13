package strategy;

import javax.sound.sampled.AudioFormat;

/**
 * Define el comportamiento de un preset del ecualizador.
 */
public interface EcualizadorStrategy {

    byte[] procesar(byte[] datos, AudioFormat formato);

    String getNombre();

    double getGraves();

    double getMedios();

    double getAgudos();
}
