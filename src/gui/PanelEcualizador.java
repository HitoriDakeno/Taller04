package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.util.ArrayList;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;

import primordium.ISistema;

/**
 * Panel que permite elegir presets y visualizar sus tres bandas.
 */
public class PanelEcualizador extends JPanel {

    private ISistema sistema;

    private JComboBox<String> selectorPresets;

    private JSlider sliderGraves;
    private JSlider sliderMedios;
    private JSlider sliderAgudos;

    private JLabel valorGraves;
    private JLabel valorMedios;
    private JLabel valorAgudos;

    /**
     * Construye la pestaña del ecualizador.
     */
    public PanelEcualizador(ISistema sistema) {

        this.sistema = sistema;

        setLayout(new BorderLayout(10, 10));

        setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20 ));

        JPanel arriba = new JPanel(new FlowLayout());

        arriba.add(new JLabel("Seleccionar preset:"));

        selectorPresets = new JComboBox<String>();

        ArrayList<String> nombres = sistema.obtenerNombresPresets();

        for (int i = 0; i < nombres.size(); i++) {

            selectorPresets.addItem(nombres.get(i));
        }

        selectorPresets.setSelectedItem(sistema.obtenerPreset());

        arriba.add(selectorPresets);

        add(arriba, BorderLayout.NORTH);

        JPanel bandas = new JPanel(new GridLayout(1, 3, 20, 10));

        sliderGraves = crearSlider();

        sliderMedios = crearSlider();

        sliderAgudos = crearSlider();

        valorGraves = new JLabel("1.0x", JLabel.CENTER);

        valorMedios = new JLabel("1.0x", JLabel.CENTER);

        valorAgudos = new JLabel("1.0x", JLabel.CENTER);

        bandas.add(crearPanelBanda("Graves",sliderGraves,valorGraves));

        bandas.add(crearPanelBanda("Medios",sliderMedios,valorMedios));

        bandas.add(crearPanelBanda("Agudos",sliderAgudos,valorAgudos));

        add(bandas, BorderLayout.CENTER);

        JLabel nota = new JLabel("El preset se aplica al audio actual "+ "sin reiniciar su posición.", SwingConstants.CENTER);

        add(nota, BorderLayout.SOUTH);

        selectorPresets.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                String nombre =
                        (String) selectorPresets.getSelectedItem();

                if (nombre != null) {

                    sistema.cambiarPreset(nombre);
                }

                actualizarValores();
            }
        });

        actualizarValores();
    }

    /**
     * Crea un slider vertical para mostrar un valor.
     */
    private JSlider crearSlider() {

        JSlider slider = new JSlider(SwingConstants.VERTICAL,0,200, 100);

        slider.setMajorTickSpacing(50);

        slider.setPaintTicks(true);

        slider.setPaintLabels(true);

        slider.setEnabled(false);

        return slider;
    }

    /**
     * Construye el panel correspondiente a una banda.
     */
    private JPanel crearPanelBanda(String nombre, JSlider slider, JLabel valor) {

        JPanel panel = new JPanel(new BorderLayout());

        panel.add(new JLabel(nombre, JLabel.CENTER),BorderLayout.NORTH);

        panel.add(slider, BorderLayout.CENTER);

        panel.add(valor, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Actualiza los valores visuales según el preset activo.
     */
    private void actualizarValores() {

        double[] valores = sistema.obtenerValoresPreset();

        sliderGraves.setValue((int) (valores[0] * 100));

        sliderMedios.setValue((int) (valores[1] * 100));

        sliderAgudos.setValue((int) (valores[2] * 100));

        valorGraves.setText(String.format("%.1fx", valores[0]));

        valorMedios.setText(String.format("%.1fx", valores[1]));

        valorAgudos.setText(String.format("%.1fx", valores[2]));
    }
}
