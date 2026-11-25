package Interfaz;

import Torneo.Torneo;
import Club.Club;
import Persona.Jugador;
import Estadisticas.GeneradorEstadisticas;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.util.List;
import java.util.Map;

public class PanelJugadores extends JPanel {

    private Torneo torneo;
    private List<Jugador> jugadores;

    private DefaultTableModel modelo;

    public PanelJugadores(
            Torneo torneo,
            List<Jugador> jugadores) {

        this.torneo = torneo;
        this.jugadores = jugadores;

        setLayout(new BorderLayout());

        String[] columnas = {
                "Nombre", "Club", "Goles",
                "Numero", "Tarjetas"
        };

        modelo = new DefaultTableModel(columnas, 0) {

            @Override
            public boolean isCellEditable(
                    int fila, int columna) {
                return false;
            }
        };

        JTable tabla = new JTable(modelo);

        tabla.setRowHeight(30);

        add(
                new JScrollPane(tabla),
                BorderLayout.CENTER
        );

        actualizar();
    }

    public void actualizar() {

        modelo.setRowCount(0);

        GeneradorEstadisticas generador =
                new GeneradorEstadisticas();

        Map<Jugador, Integer> goles =
                generador.obtenerGolesPorJugador(torneo);

        Map<Jugador, Integer> tarjetas =
                generador.obtenerTarjetasPorJugador(torneo);

        for (Jugador jugador : jugadores) {

            Club club = jugador.ObtenerClubActual();

            modelo.addRow(new Object[] {

                    jugador.toString(),

                    club == null
                            ? "Sin club"
                            : club.getNombre(),

                    goles.getOrDefault(jugador, 0),

                    jugador.getNumeroCamiseta(),

                    tarjetas.getOrDefault(jugador, 0)
            });
        }
    }
}