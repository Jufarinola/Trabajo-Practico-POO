package Interfaz;

import Torneo.Torneo;
import Partido.Partido;
import Partido.EstadoPartido;
import Evento.Evento;
import Evento.Gol;

import javax.swing.*;
import java.awt.*;

public class PanelPartidos extends JPanel {

    private JPanel listaPartidos;
    private Torneo torneo;

    public PanelPartidos(Torneo torneo) {

        this.torneo = torneo;

        setLayout(new BorderLayout());
        setBackground(new Color(10, 33, 60));

        // Titulo principal
        JLabel titulo = new JLabel("Partidos recientes");

        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);

        titulo.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        add(titulo, BorderLayout.NORTH);

        // Contenedor de las tarjetas
        listaPartidos = new JPanel();

        listaPartidos.setLayout(
                new BoxLayout(listaPartidos, BoxLayout.Y_AXIS)
        );

        listaPartidos.setBackground(new Color(10, 33, 60));

        // Barra de desplazamiento
        JScrollPane scroll = new JScrollPane(listaPartidos);

        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(scroll, BorderLayout.CENTER);

        actualizar();
    }

    // ACTUALIZAR LOS PARTIDOS
    public void actualizar() {

        listaPartidos.removeAll();

        for (Partido partido : torneo.obtenerPartidos()) {

            // Mostrar solamente partidos finalizados
            if (partido.getEstado() != EstadoPartido.FINALIZADO) {
                continue;
            }

            StringBuilder goleadoresLocal = new StringBuilder();
            StringBuilder goleadoresVisitante = new StringBuilder();

            // Recorrer los eventos del partido
            for (Evento evento : partido.getEventos()) {

                if (evento instanceof Gol) {

                    Gol gol = (Gol) evento;

                    String descripcion =
                            gol.getJugador().getNombre()
                                    + " " + gol.getMinuto() + "'";

                    // Gol del equipo local
                    if (gol.getClub() == partido.getClubLocal()) {

                        if (goleadoresLocal.length() > 0) {
                            goleadoresLocal.append(", ");
                        }

                        goleadoresLocal.append(descripcion);

                        // Gol del equipo visitante
                    } else {

                        if (goleadoresVisitante.length() > 0) {
                            goleadoresVisitante.append(", ");
                        }

                        goleadoresVisitante.append(descripcion);
                    }
                }
            }

            String estadio;

            if (partido.getEstadio() == null) {

                estadio = "Estadio no registrado";

            } else {

                estadio = partido.getEstadio().getNombre();
            }

            // Crear la tarjeta del partido
            agregarPartido(
                    partido.getClubLocal().getNombre(),
                    partido.getClubVisitante().getNombre(),
                    partido.getGolesLocal(),
                    partido.getGolesVisitante(),
                    partido.getFechaHora().toString(),
                    goleadoresLocal.toString(),
                    goleadoresVisitante.toString(),
                    estadio
            );
        }

        listaPartidos.revalidate();
        listaPartidos.repaint();
    }

    // CREAR TARJETA DE PARTIDO
    public void agregarPartido(
            String local,
            String visitante,
            int golesLocal,
            int golesVisitante,
            String fecha,
            String goleadoresLocal,
            String goleadoresVisitante,
            String estadio) {

        // Tarjeta
        JPanel tarjeta = new JPanel(new BorderLayout(10, 10));

        tarjeta.setBackground(new Color(235, 242, 250));

        tarjeta.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        tarjeta.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 190)
        );

        tarjeta.setPreferredSize(new Dimension(450, 190));

        // Fecha
        JLabel fechaPartido = new JLabel(
                fecha, SwingConstants.CENTER
        );

        fechaPartido.setFont(new Font("Arial", Font.PLAIN, 13));

        tarjeta.add(fechaPartido, BorderLayout.NORTH);

        // Zona central
        JPanel centro = new JPanel(new GridLayout(1, 3, 10, 0));

        centro.setOpaque(false);

        // Equipo local
        JLabel equipoLocal = new JLabel(
                local, SwingConstants.CENTER
        );

        equipoLocal.setFont(new Font("Arial", Font.BOLD, 15));

        // Resultado
        JLabel resultado = new JLabel(
                golesLocal + " - " + golesVisitante,
                SwingConstants.CENTER
        );

        resultado.setFont(new Font("Arial", Font.BOLD, 30));
        resultado.setForeground(new Color(10, 33, 60));

        // Equipo visitante
        JLabel equipoVisitante = new JLabel(
                visitante, SwingConstants.CENTER
        );

        equipoVisitante.setFont(new Font("Arial", Font.BOLD, 15));

        centro.add(equipoLocal);
        centro.add(resultado);
        centro.add(equipoVisitante);

        tarjeta.add(centro, BorderLayout.CENTER);

        // Informacion inferior
        JPanel informacion = new JPanel(
                new GridLayout(3, 1, 0, 5)
        );

        informacion.setOpaque(false);

        JLabel golesL = new JLabel(
                "Local: " + goleadoresLocal
        );

        JLabel golesV = new JLabel(
                "Visitante: " + goleadoresVisitante
        );

        JLabel lugar = new JLabel(
                "Estadio: " + estadio
        );

        golesL.setFont(new Font("Arial", Font.PLAIN, 12));
        golesV.setFont(new Font("Arial", Font.PLAIN, 12));
        lugar.setFont(new Font("Arial", Font.PLAIN, 12));

        informacion.add(golesL);
        informacion.add(golesV);
        informacion.add(lugar);

        tarjeta.add(informacion, BorderLayout.SOUTH);

        // Agregar tarjeta a la lista
        listaPartidos.add(tarjeta);
        listaPartidos.add(Box.createVerticalStrut(10));

        listaPartidos.revalidate();
        listaPartidos.repaint();
    }
}