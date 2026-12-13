package domain;

import java.util.ArrayList;

import strategy.EcualizadorBandas;
import strategy.EcualizadorStrategy;

/**
 * Factory que crea los ocho presets del ecualizador.
 */
public class EcualizadorFactory {

    /**
     * Constructor privado.
     */
    private EcualizadorFactory() {
    }

    /**
     * Devuelve todos los presets disponibles.
     */
    public static ArrayList<EcualizadorStrategy> crearPresets() {

        ArrayList<EcualizadorStrategy> presets =new ArrayList<EcualizadorStrategy>();

        presets.add(new EcualizadorBandas("Flat", 1.0, 1.0, 1.0));

        presets.add(new EcualizadorBandas("Bass Boost", 2.0, 1.0, 1.0));

        presets.add(new EcualizadorBandas("High Boost", 1.0, 1.0, 2.0));

        presets.add(new EcualizadorBandas("Vocal", 0.6, 1.6, 0.8));

        presets.add(new EcualizadorBandas("Clásica", 1.2, 1.0, 1.5));

        presets.add(new EcualizadorBandas("Jazz", 1.4, 0.8, 1.2));

        presets.add(new EcualizadorBandas("Pop", 0.8, 1.4, 1.2));

        presets.add(new EcualizadorBandas("Rock", 1.8, 0.7, 1.6));

        return presets;
    }
}


