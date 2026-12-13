package gui;


import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.util.ArrayList;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import domain.Cancion;
import domain.ListaReproduccion;

import primordium.ISistema;

/**
 * Panel para crear, administrar y reproducir playlists.
 */
public class PanelPlaylists extends JPanel {

    private ISistema sistema;

    private DefaultListModel<ListaReproduccion> modeloPlaylists;

    private DefaultListModel<Cancion> modeloCanciones;

    private JList<ListaReproduccion> listaPlaylists;

    private JList<Cancion> listaCanciones;

    /**
     * Construye la pestaña de playlists.
     */
    public PanelPlaylists(ISistema sistema) {

        this.sistema = sistema;

        setLayout(new BorderLayout(10, 10));

        setBorder(
                javax.swing.BorderFactory.createEmptyBorder(
                        15, 15, 15, 15
                )
        );

        modeloPlaylists =
                new DefaultListModel<ListaReproduccion>();

        modeloCanciones =
                new DefaultListModel<Cancion>();

        listaPlaylists =
                new JList<ListaReproduccion>(modeloPlaylists);

        listaCanciones =
                new JList<Cancion>(modeloCanciones);

        JPanel listas = new JPanel(
                new GridLayout(1, 2, 10, 10)
        );

        listas.add(new JScrollPane(listaPlaylists));

        listas.add(new JScrollPane(listaCanciones));

        add(listas, BorderLayout.CENTER);

        JPanel botones = new JPanel();

        JButton crear = new JButton("Crear playlist");

        JButton agregar = new JButton("Agregar canción");

        JButton eliminar = new JButton("Eliminar canción");

        JButton reproducir = new JButton("Reproducir playlist");

        botones.add(crear);

        botones.add(agregar);

        botones.add(eliminar);

        botones.add(reproducir);

        add(botones, BorderLayout.SOUTH);

        crear.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                crearPlaylist();
            }
        });

        agregar.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                agregarCancion();
            }
        });

        eliminar.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                eliminarCancion();
            }
        });

        reproducir.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                reproducirPlaylist();
            }
        });

        listaPlaylists.addListSelectionListener(
                new ListSelectionListener() {

            @Override
            public void valueChanged(ListSelectionEvent e) {

                if (!e.getValueIsAdjusting()) {
                    actualizarCanciones();
                }
            }
        });

        actualizarPlaylists();
    }

    /**
     * Actualiza la lista de playlists.
     */
    private void actualizarPlaylists() {

        ListaReproduccion seleccionada =
                listaPlaylists.getSelectedValue();

        modeloPlaylists.clear();

        ArrayList<ListaReproduccion> playlists =
                sistema.obtenerPlaylists();

        for (int i = 0; i < playlists.size(); i++) {

            modeloPlaylists.addElement(playlists.get(i));
        }

        if (seleccionada != null) {

            listaPlaylists.setSelectedValue(
                    seleccionada,
                    true
            );
        }

        if (listaPlaylists.getSelectedValue() == null
                && modeloPlaylists.size() > 0) {

            listaPlaylists.setSelectedIndex(0);
        }

        actualizarCanciones();
    }

    /**
     * Actualiza las canciones de la playlist seleccionada.
     */
    private void actualizarCanciones() {

        modeloCanciones.clear();

        ListaReproduccion playlist =
                listaPlaylists.getSelectedValue();

        if (playlist == null) {
            return;
        }

        ArrayList<Cancion> canciones =
                playlist.getCanciones();

        for (int i = 0; i < canciones.size(); i++) {

            modeloCanciones.addElement(canciones.get(i));
        }
    }

    /**
     * Solicita el nombre y crea una playlist.
     */
    private void crearPlaylist() {

        String nombre = JOptionPane.showInputDialog(
                this,
                "Ingrese el nombre de la playlist:"
        );

        if (nombre == null) {
            return;
        }

        if (!sistema.crearPlaylist(nombre)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Nombre vacío, inválido o ya utilizado."
            );
        }

        actualizarPlaylists();
    }

    /**
     * Permite seleccionar una canción y agregarla a la playlist actual.
     */
    private void agregarCancion() {

        ListaReproduccion playlist =
                listaPlaylists.getSelectedValue();

        if (playlist == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Primero cree o seleccione una playlist."
            );

            return;
        }

        ArrayList<Cancion> canciones =
                sistema.obtenerCanciones();

        if (canciones.size() == 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "No hay canciones en la biblioteca."
            );

            return;
        }

        JComboBox<Cancion> selector =
                new JComboBox<Cancion>();

        for (int i = 0; i < canciones.size(); i++) {

            selector.addItem(canciones.get(i));
        }

        int opcion = JOptionPane.showConfirmDialog(
                this,
                selector,
                "Seleccione una canción",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (opcion == JOptionPane.OK_OPTION) {

            Cancion cancion =
                    (Cancion) selector.getSelectedItem();

            if (cancion != null
                    && !sistema.agregarCancionPlaylist(
                            playlist,
                            cancion)) {

                JOptionPane.showMessageDialog(
                        this,
                        "La canción ya estaba agregada."
                );
            }
        }

        actualizarCanciones();
    }

    /**
     * Elimina una canción de la playlist actual.
     */
    private void eliminarCancion() {

        ListaReproduccion playlist =
                listaPlaylists.getSelectedValue();

        Cancion cancion =
                listaCanciones.getSelectedValue();

        if (playlist == null || cancion == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione una playlist y una canción."
            );

            return;
        }

        playlist.eliminarCancion(cancion);

        actualizarCanciones();
    }

    /**
     * Reproduce la playlist seleccionada.
     */
    private void reproducirPlaylist() {

        ListaReproduccion playlist =
                listaPlaylists.getSelectedValue();

        if (playlist == null
                || !sistema.reproducirPlaylist(playlist)) {

            String error = sistema.obtenerUltimoError();

            if (error == null) {

                error = "Seleccione una playlist que contenga canciones.";
            }

            JOptionPane.showMessageDialog(
                    this,
                    error
            );
        }
    }
}

