package gui;


import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.util.ArrayList;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import domain.Audio;
import domain.Cancion;
import domain.ListaReproduccion;

import primordium.ISistema;

/**
 * Panel que permite buscar y reproducir los audios de la biblioteca.
 */
public class PanelBiblioteca extends JPanel {

    private ISistema sistema;

    private JTextField campoBuscar;

    private DefaultListModel<Audio> modelo;

    private JList<Audio> lista;

    /**
     * Construye el panel de biblioteca.
     */
    public PanelBiblioteca(ISistema sistema) {

        this.sistema = sistema;

        setLayout(new BorderLayout(10, 10));

        setBorder(javax.swing.BorderFactory.createEmptyBorder( 15, 15, 15, 15));

        JPanel arriba = new JPanel(new BorderLayout(10, 10));

        arriba.add(
                new JLabel("Buscar por título, artista o género:"),BorderLayout.WEST);

        campoBuscar = new JTextField();

        arriba.add(campoBuscar,BorderLayout.CENTER);

        add(arriba, BorderLayout.NORTH);

        modelo = new DefaultListModel<Audio>();

        lista = new JList<Audio>(modelo);

        add(new JScrollPane(lista),BorderLayout.CENTER);

        JPanel abajo = new JPanel(new FlowLayout());

        JButton reproducir = new JButton("Reproducir");

        JButton agregar = new JButton("Agregar a playlist");

        abajo.add(reproducir);

        abajo.add(agregar);

        add(abajo, BorderLayout.SOUTH);

        reproducir.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                reproducirAudio();
            }
        });

        agregar.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                agregarPlaylist();
            }
        });

        campoBuscar.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarLista();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarLista();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarLista();
            }
        });

        actualizarLista();
    }

    /**
     * Actualiza la lista usando el filtro ingresado.
     */
    private void actualizarLista() {

        modelo.clear();

        ArrayList<Audio> audios = sistema.buscarAudios(campoBuscar.getText());

        for (int i = 0; i < audios.size(); i++) {

            modelo.addElement(audios.get(i));
        }
    }

    /**
     * Reproduce el audio seleccionado.
     */
    private void reproducirAudio() {

        Audio audio = lista.getSelectedValue();

        if (audio == null) {

            JOptionPane.showMessageDialog(this,"Seleccione un audio.");

            return;
        }

        if (!sistema.reproducirAudio(audio)) {

            String error = sistema.obtenerUltimoError();

            if (error == null) {

                error = "No se pudo reproducir el audio. "+ "Revise su ruta y formato.";
            }

            JOptionPane.showMessageDialog( this,error,"Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Agrega una canción a la playlist seleccionada.
     */
    private void agregarPlaylist() {

        Audio audio = lista.getSelectedValue();

        if (audio == null) {

            JOptionPane.showMessageDialog(this, "Seleccione un audio."
            );

            return;
        }

        if (!(audio instanceof Cancion)) {

            JOptionPane.showMessageDialog(this,"Los podcasts no se pueden agregar a playlists."
            );

            return;
        }

        ArrayList<ListaReproduccion> playlists = sistema.obtenerPlaylists();

        if (playlists.size() == 0) {

            JOptionPane.showMessageDialog(this,"Primero debe crear una playlist.");

            return;
        }

        JComboBox<ListaReproduccion> selector = new JComboBox<ListaReproduccion>();

        for (int i = 0; i < playlists.size(); i++) {

            selector.addItem(playlists.get(i));
        }

        int opcion = JOptionPane.showConfirmDialog(this,selector,"Seleccione una playlist", JOptionPane.OK_CANCEL_OPTION);

        if (opcion == JOptionPane.OK_OPTION) {

            ListaReproduccion playlist = (ListaReproduccion) selector.getSelectedItem();

            if (playlist != null) {

                boolean correcto = sistema.agregarCancionPlaylist(playlist, (Cancion) audio);

                if (correcto) {

                    JOptionPane.showMessageDialog(this,"Canción agregada correctamente.");

                } else {

                    JOptionPane.showMessageDialog(this,"La canción ya estaba agregada.");
                }
            }
        }
    }
}
