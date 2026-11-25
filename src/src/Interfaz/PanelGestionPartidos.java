package Interfaz;

import Controladores.ControladorPartidos;
import Partido.Partido;
import Persona.Jugador;
import Club.Club;
import Persona.Arbitro;
import Estadio.Estadio;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;

public class PanelGestionPartidos extends JPanel {

    private ControladorPartidos controlador;

    private JComboBox<Partido> selectorPartidos;

    private JLabel marcador;

    private Runnable actualizarVistas;

    public PanelGestionPartidos(
            ControladorPartidos controlador,
            Runnable actualizarVistas) {

        this.controlador = controlador;
        this.actualizarVistas = actualizarVistas;

        setLayout(new BorderLayout(10, 10));

        selectorPartidos = new JComboBox<>();

        marcador = new JLabel(
                "0 - 0",
                SwingConstants.CENTER
        );

        marcador.setFont(
                new Font("Arial", Font.BOLD, 30)
        );

        JPanel superior = new JPanel(
                new GridLayout(2, 1)
        );

        superior.add(selectorPartidos);
        superior.add(marcador);

        add(superior, BorderLayout.NORTH);

        JPanel botones = new JPanel(
                new GridLayout(3, 2, 10, 10)
        );

        agregarBoton(botones, "Programar partido",
                () -> programar());

        agregarBoton(botones, "Iniciar partido",
                () -> controlador.iniciarPartido(
                        partidoSeleccionado()
                ));

        agregarBoton(botones, "Registrar gol",
                () -> cargarGol());

        agregarBoton(botones, "Registrar tarjeta",
                () -> cargarTarjeta());

        agregarBoton(botones, "Registrar cambio",
                () -> cargarCambio());

        agregarBoton(botones, "Finalizar partido",
                () -> controlador.finalizarPartido(
                        partidoSeleccionado()
                ));

        add(botones, BorderLayout.CENTER);

        selectorPartidos.addActionListener(
                e -> actualizarMarcador()
        );

        actualizar();
    }

    private void agregarBoton(
            JPanel panel,
            String nombre,
            Runnable accion) {

        JButton boton = new JButton(nombre);

        boton.addActionListener(e -> {

            try {

                accion.run();

                actualizarVistas.run();

            } catch (RuntimeException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        panel.add(boton);
    }

    private Partido partidoSeleccionado() {

        Partido partido = (Partido)
                selectorPartidos.getSelectedItem();

        if (partido == null) {
            throw new IllegalStateException(
                    "Seleccione un partido"
            );
        }

        return partido;
    }

    public void actualizar() {

        Partido seleccionado = (Partido)
                selectorPartidos.getSelectedItem();

        selectorPartidos.removeAllItems();

        for (Partido partido : controlador.getPartidos()) {
            selectorPartidos.addItem(partido);
        }

        if (seleccionado != null) {
            selectorPartidos.setSelectedItem(seleccionado);
        }

        actualizarMarcador();
    }

    private void actualizarMarcador() {

        Partido partido = (Partido)
                selectorPartidos.getSelectedItem();

        if (partido == null) {
            marcador.setText("Sin partidos");
            return;
        }

        marcador.setText(
                partido.obtenerMarcador()
                        + " | " + partido.getEstado()
        );
    }

    private void programar() {

        JComboBox<Club> local = new JComboBox<>(
                controlador.getClubes().toArray(new Club[0])
        );

        JComboBox<Club> visitante = new JComboBox<>(
                controlador.getClubes().toArray(new Club[0])
        );

        JComboBox<Estadio> estadio = new JComboBox<>(
                controlador.getEstadios().toArray(new Estadio[0])
        );

        Arbitro[] arbitros = controlador
                .getArbitros().toArray(new Arbitro[0]);

        JComboBox<Arbitro> principal =
                new JComboBox<>(arbitros);

        JComboBox<Arbitro> asistente1 =
                new JComboBox<>(arbitros);

        JComboBox<Arbitro> asistente2 =
                new JComboBox<>(arbitros);

        JTextField fecha = new JTextField(
                "2026-12-01T18:00"
        );

        Object[] campos = {
                "Local", local,
                "Visitante", visitante,
                "Fecha (AAAA-MM-DDTHH:MM)", fecha,
                "Estadio", estadio,
                "Arbitro principal", principal,
                "Asistente 1", asistente1,
                "Asistente 2", asistente2
        };

        int resultado = JOptionPane.showConfirmDialog(
                this,
                campos,
                "Programar partido",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (resultado == JOptionPane.OK_OPTION) {

            controlador.programarPartido(
                    (Club) local.getSelectedItem(),
                    (Club) visitante.getSelectedItem(),
                    LocalDateTime.parse(fecha.getText()),
                    (Estadio) estadio.getSelectedItem(),
                    (Arbitro) principal.getSelectedItem(),
                    (Arbitro) asistente1.getSelectedItem(),
                    (Arbitro) asistente2.getSelectedItem()
            );
        }
    }

    private void cargarGol() {

        Partido partido = partidoSeleccionado();

        JComboBox<Jugador> jugador = selectorJugadores(
                partido
        );

        JTextField minuto = new JTextField();

        JComboBox<String> tipo = new JComboBox<>(
                new String[]{"Jugada", "Penal", "Tiro libre"}
        );

        Object[] campos = {
                "Jugador", jugador,
                "Minuto", minuto,
                "Tipo de gol", tipo
        };

        int resultado = JOptionPane.showConfirmDialog(
                this,
                campos,
                "Registrar gol",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (resultado == JOptionPane.OK_OPTION) {

            controlador.registrarGol(
                    partido,
                    (Jugador) jugador.getSelectedItem(),
                    Integer.parseInt(minuto.getText()),
                    (String) tipo.getSelectedItem()
            );
        }
    }

    private void cargarTarjeta() {

        Partido partido = partidoSeleccionado();

        JComboBox<Jugador> jugador =
                selectorJugadores(partido);

        JTextField minuto = new JTextField();

        JComboBox<String> color = new JComboBox<>(
                new String[]{"Amarilla", "Roja"}
        );

        Object[] campos = {
                "Jugador", jugador,
                "Minuto", minuto,
                "Tarjeta", color
        };

        int resultado = JOptionPane.showConfirmDialog(
                this,
                campos,
                "Registrar tarjeta",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (resultado == JOptionPane.OK_OPTION) {

            controlador.registrarTarjeta(
                    partido,
                    (Jugador) jugador.getSelectedItem(),
                    Integer.parseInt(minuto.getText()),
                    (String) color.getSelectedItem()
            );
        }
    }

    private void cargarCambio() {

        Partido partido = partidoSeleccionado();

        JComboBox<Jugador> entra =
                selectorJugadores(partido);

        JComboBox<Jugador> sale =
                selectorJugadores(partido);

        JTextField minuto = new JTextField();

        Object[] campos = {
                "Jugador que entra", entra,
                "Jugador que sale", sale,
                "Minuto", minuto
        };

        int resultado = JOptionPane.showConfirmDialog(
                this,
                campos,
                "Registrar cambio",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (resultado == JOptionPane.OK_OPTION) {

            controlador.registrarCambio(
                    partido,
                    (Jugador) entra.getSelectedItem(),
                    (Jugador) sale.getSelectedItem(),
                    Integer.parseInt(minuto.getText())
            );
        }
    }

    private JComboBox<Jugador> selectorJugadores(
            Partido partido) {

        return new JComboBox<>(
                controlador.obtenerJugadores(partido)
                        .toArray(new Jugador[0])
        );
    }
}