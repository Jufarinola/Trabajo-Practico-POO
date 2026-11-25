package Interfaz;

import Controladores.ControladorPartidos;
import Partido.Partido;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PanelCalendario extends JPanel {

    private ControladorPartidos controlador;

    private JTable tabla;

    private DefaultTableModel modelo;

    private List<Partido> partidosMostrados;

    private Runnable actualizarVistas;

    public PanelCalendario(
            ControladorPartidos controlador,
            Runnable actualizarVistas) {

        this.controlador = controlador;
        this.actualizarVistas = actualizarVistas;

        setLayout(new BorderLayout());

        String[] columnas = {
                "Fecha y hora",
                "Local",
                "Visitante",
                "Estadio",
                "Arbitro",
                "Estado"
        };

        modelo = new DefaultTableModel(columnas, 0) {

            @Override
            public boolean isCellEditable(
                    int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modelo);

        add(
                new JScrollPane(tabla),
                BorderLayout.CENTER
        );

        JButton generar = new JButton(
                "Generar fixture"
        );

        JButton reprogramar = new JButton(
                "Reprogramar partido"
        );

        JPanel botones = new JPanel();

        botones.add(generar);
        botones.add(reprogramar);

        add(botones, BorderLayout.NORTH);

        generar.addActionListener(e -> generarFixture());

        reprogramar.addActionListener(e -> reprogramar());

        actualizar();
    }

    public void actualizar() {

        modelo.setRowCount(0);

        partidosMostrados = new ArrayList<>(
                controlador.getPartidos()
        );

        partidosMostrados.sort(
                (a, b) -> a.getFechaHora()
                        .compareTo(b.getFechaHora())
        );

        for (Partido partido : partidosMostrados) {

            modelo.addRow(new Object[] {

                    partido.getFechaHora(),

                    partido.getClubLocal().getNombre(),

                    partido.getClubVisitante().getNombre(),

                    partido.getEstadio() == null
                            ? "Sin estadio"
                            : partido.getEstadio().getNombre(),

                    partido.getArbitroPrincipal().getNombre(),

                    partido.getEstado()
            });
        }
    }

    private void generarFixture() {

        String fecha = JOptionPane.showInputDialog(
                this,
                "Fecha inicial (AAAA-MM-DDTHH:MM)"
        );

        if (fecha == null) {
            return;
        }

        try {

            controlador.generarFixture(
                    LocalDateTime.parse(fecha)
            );

            actualizarVistas.run();

        } catch (RuntimeException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage()
            );
        }
    }

    private void reprogramar() {

        int fila = tabla.getSelectedRow();

        if (fila == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione un partido"
            );

            return;
        }

        Partido partido = partidosMostrados.get(
                tabla.convertRowIndexToModel(fila)
        );

        String fecha = JOptionPane.showInputDialog(
                this,
                "Ingrese la nueva fecha y hora",
                partido.getFechaHora().toString()
        );

        if (fecha == null) {
            return;
        }

        try {

            controlador.reprogramarPartido(
                    partido,
                    LocalDateTime.parse(fecha)
            );

            actualizarVistas.run();

        } catch (RuntimeException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage()
            );
        }
    }
}