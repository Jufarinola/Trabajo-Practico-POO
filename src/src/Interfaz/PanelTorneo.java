package Interfaz;

import Club.Club;
import Torneo.Torneo;
import Estadisticas.GeneradorEstadisticas;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;

public class PanelTorneo extends JPanel {

    private Torneo torneo;
    private DefaultTableModel modelo;

    public PanelTorneo(Torneo torneo) {

        this.torneo = torneo;

        setLayout(new BorderLayout());

        String[] columnas = {
                "Posicion", "Club", "Pts"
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

        Map<Club, Integer> posiciones =
                generador.obtenerTablaPosiciones(torneo);

        int posicion = 1;

        for (Map.Entry<Club, Integer> entrada
                : posiciones.entrySet()) {

            modelo.addRow(new Object[] {

                    posicion++,

                    entrada.getKey().getNombre(),

                    entrada.getValue()
            });
        }
    }
}