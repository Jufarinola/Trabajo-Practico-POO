package Archivos;

import Club.Club;
import Estadio.Estadio;
import Evento.Evento;
import Evento.Gol;
import Evento.Tarjeta;
import Evento.Cambio;
import Evento.Falta;
import Evento.Remate;
import Partido.Partido;
import Partido.EstadoPartido;
import Persona.Jugador;
import Persona.Arbitro;
import Torneo.Torneo;

import java.io.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

public class ArchivoPartidos {

    private static final String RUTA = "resultados.txt";

    private static final String ENCABEZADO =
            "ID;LOCAL;VISITANTE;FECHA;ESTADO;ESTADIO;"
                    + "ARBITRO_PRINCIPAL;ASISTENTE1;ASISTENTE2;"
                    + "EVENTOS";

    // GUARDAR PARTIDOS

    public void guardarPartidos(List<Partido> partidos) {

        try (BufferedWriter escritor = new BufferedWriter(
                new FileWriter(RUTA))) {

            escritor.write(ENCABEZADO);
            escritor.newLine();

            int id = 1;

            for (Partido partido : partidos) {

                StringBuilder eventos = new StringBuilder();

                for (Evento evento : partido.getEventos()) {

                    if (eventos.length() > 0) {
                        eventos.append("|");
                    }

                    eventos.append(convertirEvento(evento));
                }

                escritor.write(
                        id + ";" +
                                partido.getClubLocal().getNombre() + ";" +
                                partido.getClubVisitante().getNombre() + ";" +
                                partido.getFechaHora() + ";" +
                                partido.getEstado() + ";" +
                                partido.getEstadio().getNombre() + ";" +
                                partido.getArbitroPrincipal().getDni() + ";" +
                                partido.getArbitroAsistente1().getDni() + ";" +
                                partido.getArbitroAsistente2().getDni() + ";" +
                                eventos
                );

                escritor.newLine();

                id++;
            }

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Error al guardar partidos", e
            );
        }
    }

    // CONVERTIR EVENTO A TEXTO

    private String convertirEvento(Evento evento) {

        if (evento instanceof Gol) {

            Gol gol = (Gol) evento;

            return "Gol:" +
                    gol.getJugador().getDni() + ":" +
                    gol.getClub().getNombre() + ":" +
                    gol.getMinuto() + ":" +
                    gol.getTipoGol();

        } else if (evento instanceof Tarjeta) {

            Tarjeta tarjeta = (Tarjeta) evento;

            return "Tarjeta:" +
                    tarjeta.getJugador().getDni() + ":" +
                    tarjeta.getMinuto() + ":" +
                    tarjeta.getColor();

        } else if (evento instanceof Cambio) {

            Cambio cambio = (Cambio) evento;

            return "Cambio:" +
                    cambio.getJugadorEntra().getDni() + ":" +
                    cambio.getJugador().getDni() + ":" +
                    cambio.getMinuto();

        } else if (evento instanceof Falta) {

            return "Falta:" +
                    evento.getJugador().getDni() + ":" +
                    evento.getMinuto();

        } else if (evento instanceof Remate) {

            return "Remate:" +
                    evento.getJugador().getDni() + ":" +
                    evento.getMinuto();
        }

        throw new IllegalArgumentException(
                "Tipo de evento desconocido"
        );
    }

    // CARGAR PARTIDOS DESDE EL ARCHIVO

    public void cargarPartidos(
            Torneo torneo,
            List<Jugador> jugadores,
            List<Arbitro> arbitros,
            List<Estadio> estadios) {

        File archivo = new File(RUTA);

        if (!archivo.exists() || archivo.length() == 0) {
            return;
        }

        if (!torneo.obtenerPartidos().isEmpty()) {
            throw new IllegalStateException(
                    "El torneo ya contiene partidos"
            );
        }

        try (BufferedReader lector = new BufferedReader(
                new FileReader(archivo))) {

            String encabezado = lector.readLine();

            if (!ENCABEZADO.equals(encabezado)) {
                throw new IllegalArgumentException(
                        "Formato de archivo incompatible"
                );
            }

            String linea;

            while ((linea = lector.readLine()) != null) {

                if (linea.isBlank()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length != 10) {
                    throw new IllegalArgumentException(
                            "Registro de partido invalido"
                    );
                }

                // BUSCAR LOS OBJETOS EXISTENTES

                Club local = buscarClub(
                        torneo, datos[1]
                );

                Club visitante = buscarClub(
                        torneo, datos[2]
                );

                LocalDateTime fecha =
                        LocalDateTime.parse(datos[3]);

                EstadoPartido estado =
                        EstadoPartido.valueOf(datos[4]);

                Estadio estadio = buscarEstadio(
                        estadios, datos[5]
                );

                Arbitro principal = buscarArbitro(
                        arbitros, datos[6]
                );

                Arbitro asistente1 = buscarArbitro(
                        arbitros, datos[7]
                );

                Arbitro asistente2 = buscarArbitro(
                        arbitros, datos[8]
                );

                // CREAR PARTIDO

                Partido partido = new Partido(
                        fecha,
                        local,
                        visitante,
                        principal,
                        asistente1,
                        asistente2,
                        torneo
                );

                partido.asignarEstadio(estadio);

                // RECONSTRUIR LOS EVENTOS

                List<Evento> eventos = new ArrayList<>();

                if (!datos[9].isBlank()) {

                    String[] eventosGuardados =
                            datos[9].split("\\|");

                    for (String evento : eventosGuardados) {

                        eventos.add(
                                reconstruirEvento(
                                        evento,
                                        partido,
                                        torneo,
                                        jugadores
                                )
                        );
                    }
                }

                if (estado == EstadoPartido.PROGRAMADO
                        && !eventos.isEmpty()) {

                    throw new IllegalArgumentException(
                            "Un partido programado no puede tener eventos"
                    );
                }

                // AGREGAR PARTIDO AL TORNEO

                torneo.programarPartido(partido);

                // RECUPERAR ESTADO Y EVENTOS

                if (estado != EstadoPartido.PROGRAMADO) {

                    partido.iniciarPartido();

                    for (Evento evento : eventos) {

                        partido.registrarEvento(evento);
                    }

                    if (estado == EstadoPartido.FINALIZADO) {

                        partido.finalizarPartido();

                    } else if (estado == EstadoPartido.SUSPENDIDO) {

                        partido.suspenderPartido();
                    }
                }
            }

        } catch (IOException | RuntimeException e) {

            throw new IllegalStateException(
                    "Error al cargar partidos: " + e.getMessage(),
                    e
            );
        }
    }

    // RECONSTRUIR EVENTOS

    private Evento reconstruirEvento(
            String texto,
            Partido partido,
            Torneo torneo,
            List<Jugador> jugadores) {

        String[] datos = texto.split(":", -1);

        switch (datos[0]) {

            case "Gol":

                return new Gol(
                        Integer.parseInt(datos[3]),
                        datos[4],
                        buscarJugador(jugadores, datos[1]),
                        buscarClub(torneo, datos[2]),
                        partido
                );

            case "Tarjeta":

                return new Tarjeta(
                        Integer.parseInt(datos[2]),
                        buscarJugador(jugadores, datos[1]),
                        datos[3],
                        partido
                );

            case "Cambio":

                return new Cambio(
                        Integer.parseInt(datos[3]),
                        buscarJugador(jugadores, datos[1]),
                        buscarJugador(jugadores, datos[2]),
                        partido
                );

            case "Falta":

                return new Falta(
                        Integer.parseInt(datos[2]),
                        buscarJugador(jugadores, datos[1]),
                        partido
                );

            case "Remate":

                return new Remate(
                        Integer.parseInt(datos[2]),
                        buscarJugador(jugadores, datos[1]),
                        partido
                );

            default:

                throw new IllegalArgumentException(
                        "Evento desconocido: " + datos[0]
                );
        }
    }

    // BUSCAR CLUB

    private Club buscarClub(Torneo torneo, String nombre) {

        for (Club club : torneo.obtenerClubes()) {

            if (club.getNombre().equals(nombre)) {

                return club;
            }
        }

        throw new IllegalArgumentException(
                "Club no encontrado: " + nombre
        );
    }

    // BUSCAR JUGADOR

    private Jugador buscarJugador(
            List<Jugador> jugadores, String dni) {

        for (Jugador jugador : jugadores) {

            if (jugador.getDni().equals(dni)) {

                return jugador;
            }
        }

        throw new IllegalArgumentException(
                "Jugador no encontrado: " + dni
        );
    }

    // BUSCAR ARBITRO

    private Arbitro buscarArbitro(
            List<Arbitro> arbitros, String dni) {

        for (Arbitro arbitro : arbitros) {

            if (arbitro.getDni().equals(dni)) {

                return arbitro;
            }
        }

        throw new IllegalArgumentException(
                "Arbitro no encontrado: " + dni
        );
    }

    // BUSCAR ESTADIO

    private Estadio buscarEstadio(
            List<Estadio> estadios, String nombre) {

        for (Estadio estadio : estadios) {

            if (estadio.getNombre().equals(nombre)) {

                return estadio;
            }
        }

        throw new IllegalArgumentException(
                "Estadio no encontrado: " + nombre
        );
    }
}