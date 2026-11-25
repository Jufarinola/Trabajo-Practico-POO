package Partido;

import Club.Club;
import Estadio.Estadio;
import Evento.Evento;
import Persona.Arbitro;
import Evento.Gol;
import Torneo.Torneo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Partido {

    private LocalDateTime fechaHora;
    private EstadoPartido estado;

    private Club clubLocal;
    private Club clubVisitante;

    private int golesLocal;
    private int golesVisitante;

    private Arbitro arbitroPrincipal;
    private Arbitro arbitroAsistente1;
    private Arbitro arbitroAsistente2;

    private Estadio estadio;
    private List<Evento> eventos;

    private Torneo torneo;

    public Partido(LocalDateTime fechaHora,
                   Club clubLocal,
                   Club clubVisitante,
                   Arbitro arbitroPrincipal,
                   Arbitro arbitroAsistente1,
                   Arbitro arbitroAsistente2,
                   Torneo torneo) {

        if (fechaHora == null || torneo == null) {
            throw new IllegalArgumentException("Fecha y torneo obligatorios");
        }
        if (clubLocal == null || clubVisitante == null || clubLocal == clubVisitante) {
            throw new IllegalArgumentException("Deben participar dos clubes distintos");
        }
        if (arbitroPrincipal == null || arbitroAsistente1 == null || arbitroAsistente2 == null
                || arbitroPrincipal == arbitroAsistente1 || arbitroPrincipal == arbitroAsistente2
                || arbitroAsistente1 == arbitroAsistente2) {
            throw new IllegalArgumentException("Se requieren tres arbitros distintos");
        }
        this.fechaHora = fechaHora;
        this.clubLocal = clubLocal;
        this.clubVisitante = clubVisitante;

        this.arbitroPrincipal = arbitroPrincipal;
        this.arbitroAsistente1 = arbitroAsistente1;
        this.arbitroAsistente2 = arbitroAsistente2;

        this.estado = EstadoPartido.PROGRAMADO;
        this.golesLocal = 0;
        this.golesVisitante = 0;
        this.eventos = new ArrayList<>();

        this.torneo = torneo;
    }

    public Club getClubLocal() {
        return clubLocal;
    }

    public Club getClubVisitante() {
        return clubVisitante;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public Torneo getTorneo() {return torneo;}

    public EstadoPartido getEstado() {return estado;}

    public LocalDateTime getFecha(){return fechaHora;}

    public int getGolesLocal() {
        return golesLocal;
    }

    public int getGolesVisitante() {
        return golesVisitante;
    }



    public void iniciarPartido() {
        if (estado != EstadoPartido.PROGRAMADO) {
            throw new IllegalStateException("No se puede iniciar");
        }
        estado = EstadoPartido.EN_CURSO;
    }

    public void finalizarPartido() {
        if (estado != EstadoPartido.EN_CURSO) {
            throw new IllegalStateException("No se puede finalizar");
        }
        estado = EstadoPartido.FINALIZADO;
    }

    public void registrarEvento(Evento evento) {

        if (estado != EstadoPartido.EN_CURSO) {
            throw new IllegalStateException("El partido no esta en curso");
        }

        if (evento == null) {
            throw new IllegalArgumentException("Evento nulo");
        }

        if (evento.getPartido() != this) {
            throw new IllegalArgumentException("El evento pertenece a otro partido");
        }

        if (eventos.contains(evento)) {
            throw new IllegalArgumentException("Evento ya registrado");
        }

        if (evento instanceof Gol) {
            Gol gol = (Gol) evento;

            if (gol.getClub() == clubLocal) {
                golesLocal++;
            } else if (gol.getClub() == clubVisitante) {
                golesVisitante++;
            } else {
                throw new IllegalArgumentException(
                        "El gol no corresponde a este partido"
                );
            }
        }

        eventos.add(evento);
    }

    public void asignarEstadio(Estadio estadio) {
        this.estadio = estadio;
    }

    public String obtenerMarcador() {
        return golesLocal + " - " + golesVisitante;
    }

    public List<Evento> getEventos() {
        return new ArrayList<>(eventos);
    }

    public Estadio getEstadio() {
        return estadio;
    }

    public Arbitro getArbitroPrincipal() {
        return arbitroPrincipal;
    }

    public Arbitro getArbitroAsistente1() {
        return arbitroAsistente1;
    }

    public Arbitro getArbitroAsistente2() {
        return arbitroAsistente2;
    }

    public List<Arbitro> obtenerArbitros() {
        return List.of(
                arbitroPrincipal,
                arbitroAsistente1,
                arbitroAsistente2
        );
    }

    public void reprogramar(LocalDateTime nuevaFecha) {

        if (estado != EstadoPartido.PROGRAMADO) {
            throw new IllegalStateException(
                    "El partido no se puede reprogramar"
            );
        }

        if (nuevaFecha == null) {
            throw new IllegalArgumentException(
                    "Fecha invalida"
            );
        }

        this.fechaHora = nuevaFecha;
    }

    @Override
    public String toString() {
        return clubLocal.getNombre() + " vs "
                + clubVisitante.getNombre();
    }

    public void suspenderPartido() {

        if (estado != EstadoPartido.EN_CURSO) {

            throw new IllegalStateException(
                    "No se puede suspender el partido"
            );
        }

        estado = EstadoPartido.SUSPENDIDO;
    }


}
