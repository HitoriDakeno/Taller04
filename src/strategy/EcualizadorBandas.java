package strategy;

import javax.sound.sampled.AudioFormat;

/**
 * Ecualizador que modifica las bandas de graves, medios y agudos.
 */
public class EcualizadorBandas implements EcualizadorStrategy {

    private String nombre;

    private double graves;
    private double medios;
    private double agudos;

    /**
     * Construye un preset con sus multiplicadores.
     */
    public EcualizadorBandas(String nombre, double graves, double medios, double agudos) {

        this.nombre = nombre;
        this.graves = graves;
        this.medios = medios;
        this.agudos = agudos;
    }

    @Override
    public byte[] procesar(byte[] datos, AudioFormat formato) {

        byte[] resultado = new byte[datos.length];

        // Copiar las muestras originales.

        for (int i = 0; i < datos.length; i++) {
            resultado[i] = datos[i];
        }

        if (!formatoCompatible(formato)) {
            return resultado;
        }

        // Flat no altera las muestras.

        if (graves == 1.0 && medios == 1.0 && agudos == 1.0) {
            return resultado;
        }

        double frecuencia = formato.getSampleRate();

        double kFuerte = 1 - Math.exp(-2 * Math.PI * 250 / frecuencia
        );

        double kLeve = 1 - Math.exp(-2 * Math.PI * 4000 / frecuencia
        );

        int canales = formato.getChannels();

        int tamanoFrame = formato.getFrameSize();

        double[] suaveFuerte = new double[canales];

        double[] suaveLeve = new double[canales];

        // Procesar cada frame y cada canal por separado.

        for (int frame = 0;frame + tamanoFrame <= datos.length; frame += tamanoFrame) {

            for (int canal = 0; canal < canales; canal++) {

                int indice = frame + canal * 2;

                short muestra = (short) (((datos[indice + 1] & 0xFF) << 8) | (datos[indice] & 0xFF)
                );

                double x = muestra;

                suaveFuerte[canal] = suaveFuerte[canal] + kFuerte * (x - suaveFuerte[canal]);

                suaveLeve[canal] = suaveLeve[canal] + kLeve * (x - suaveLeve[canal]);

                double bandaGrave = suaveFuerte[canal];

                double bandaAguda = x - suaveLeve[canal];

                double bandaMedia = x - bandaGrave - bandaAguda;

                double salida = bandaGrave * graves + bandaMedia * medios + bandaAguda * agudos;

                // Limitar la muestra.

                if (salida > 32767) {
                    salida = 32767;
                }

                if (salida < -32768) {
                    salida = -32768;
                }

                short finalMuestra =
                        (short) Math.round(salida);

                resultado[indice] =
                        (byte) (finalMuestra & 0xFF);

                resultado[indice + 1] =
                        (byte) ((finalMuestra >> 8) & 0xFF);
            }
        }

        return resultado;
    }

    /**
     * Comprueba si el formato es PCM de 16 bits compatible.
     */
    private boolean formatoCompatible(AudioFormat formato) {

        if (formato == null) {
            return false;
        }

        if (!formato.getEncoding().equals(AudioFormat.Encoding.PCM_SIGNED)) {

            return false;
        }

        if (formato.getSampleSizeInBits() != 16 || formato.isBigEndian()) {

            return false;
        }

        if (formato.getChannels() < 1 || formato.getChannels() > 2) {

            return false;
        }

        if (formato.getSampleRate() <= 0) {
            return false;
        }

        return formato.getFrameSize()
                == formato.getChannels() * 2;
    }

    @Override
    public String getNombre() {
        return nombre;
    }

    @Override
    public double getGraves() {
        return graves;
    }

    @Override
    public double getMedios() {
        return medios;
    }

    @Override
    public double getAgudos() {
        return agudos;
    }
}
