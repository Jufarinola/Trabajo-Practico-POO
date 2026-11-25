package Controladores;

import Club.Club;
import Partido.Partido;
import Partido.EstadoPartido;
import Persona.Arbitro;
import Persona.Jugador;
import Estadio.Estadio;
import Evento.Gol;
import Evento.Tarjeta;
import Evento.Cambio;
import Torneo.Torneo;
import Torneo.GeneradorFixture;
import Archivos.ArchivoPartidos;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ControladorPartidos {

    private Torneo torneo;
    private List<Jugador> jugadores;
    private List<Arbitro> arbitros;
    private List<Estadio> estadios;

    public ControladorPartidos(
            Torneo torneo,
            List<Jugador> jugadores,
            List<Arbitro> arbitros,
            List<Estadio> estadios) {

        this.torneo = torneo;
        this.jugadores = jugadores;
        this.arbitros = arbitros;
        this.estadios = estadios;
    }

    public void programarPartido(
            Club local,
            Club visitante,
            LocalDateTime fecha,
            Estadio estadio,
            Arbitro principal,
            Arbitro asistente1,
            Arbitro asistente2) {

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

        torneo.programarPartido(partido);

        guardarCambios();
    }

    public void iniciarPartido(Partido partido) {

        validarPartido(partido);

        partido.iniciarPartido();

        guardarCambios();
    }

    public void finalizarPartido(Partido partido) {

        validarPartido(partido);

        partido.finalizarPartido();

        guardarCambios();
    }

    public void registrarGol(
            Partido partido,
            Jugador jugador,
            int minuto,
            String tipo) {

        validarPartido(partido);
        validarJugador(partido, jugador);

        Club club = jugador.ObtenerClubActual();

        Gol gol = new Gol(
                minuto,
                tipo,
                jugador,
                club,
                partido
        );

        partido.registrarEvento(gol);

        guardarCambios();
    }

    public void registrarTarjeta(
            Partido partido,
            Jugador jugador,
            int minuto,
            String color) {

        validarPartido(partido);
        validarJugador(partido, jugador);

        Tarjeta tarjeta = new Tarjeta(
                minuto,
                jugador,
                color,
                partido
        );

        partido.registrarEvento(tarjeta);

        guardarCambios();
    }

    public void registrarCambio(
            Partido partido,
            Jugador entra,
            Jugador sale,
            int minuto) {

        validarPartido(partido);
        validarJugador(partido, entra);
        validarJugador(partido, sale);

        if (entra == sale
                || entra.ObtenerClubActual()
                != sale.ObtenerClubActual()) {

            throw new IllegalArgumentException(
                    "Cambio invalido"
            );
        }

        Cambio cambio = new Cambio(
                minuto,
                entra,
                sale,
                partido
        );

        partido.registrarEvento(cambio);

        guardarCambios();
    }

    public void generarFixture(LocalDateTime fecha) {

        GeneradorFixture generador =
                new GeneradorFixture();

        generador.generar(
                torneo,
                fecha,
                arbitros,
                estadios
        );

        guardarCambios();
    }

    public void reprogramarPartido(
            Partido partido,
            LocalDateTime fecha) {

        torneo.reprogramarPartido(partido, fecha);

        guardarCambios();
    }

    public List<Jugador> obtenerJugadores(Partido partido) {

        List<Jugador> participantes = new ArrayList<>();

        for (Jugador jugador : jugadores) {

            Club club = jugador.ObtenerClubActual();

            if (club == partido.getClubLocal()
                    || club == partido.getClubVisitante()) {

                participantes.add(jugador);
            }
        }

        return participantes;
    }

    private void validarPartido(Partido partido) {

        if (!torneo.obtenerPartidos().contains(partido)) {
            throw new IllegalArgumentException(
                    "Partido invalido"
            );
        }
    }

    private void validarJugador(
            Partido partido, Jugador jugador) {

        if (!obtenerJugadores(partido).contains(jugador)) {
            throw new IllegalArgumentException(
                    "El jugador no participa del partido"
            );
        }
    }

    private void guardarCambios() {

        ArchivoPartidos archivo = new ArchivoPartidos();

        archivo.guardarPartidos(
                torneo.obtenerPartidos()
        );
    }

    public Torneo getTorneo() {
        return torneo;
    }

    public List<Club> getClubes() {
        return torneo.obtenerClubes();
    }

    public List<Partido> getPartidos() {
        return torneo.obtenerPartidos();
    }

    public List<Jugador> getJugadores() {
        return new ArrayList<>(jugadores);
    }

    public List<Arbitro> getArbitros() {
        return new ArrayList<>(arbitros);
    }

    public List<Estadio> getEstadios() {
        return new ArrayList<>(estadios);
    }
}