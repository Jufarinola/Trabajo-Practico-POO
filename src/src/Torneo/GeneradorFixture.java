package Torneo;

import Club.Club;
import Partido.Partido;
import Persona.Arbitro;
import Estadio.Estadio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GeneradorFixture {

    public void generar(
            Torneo torneo,
            LocalDateTime fechaInicial,
            List<Arbitro> arbitros,
            List<Estadio> estadios) {

        List<Club> clubes = torneo.obtenerClubes();

        if (clubes.size() < 2) {
            throw new IllegalArgumentException(
                    "Se necesitan al menos dos clubes"
            );
        }

        if (arbitros.size() < 3) {
            throw new IllegalArgumentException(
                    "Se necesitan tres arbitros"
            );
        }

        if (estadios.isEmpty()) {
            throw new IllegalArgumentException(
                    "No hay estadios disponibles"
            );
        }

        if (!torneo.obtenerPartidos().isEmpty()) {
            throw new IllegalStateException(
                    "El torneo ya tiene partidos programados"
            );
        }

        if (fechaInicial == null
                || fechaInicial.toLocalDate()
                .isBefore(torneo.getFechaInicio())) {

            throw new IllegalArgumentException(
                    "Fecha inicial invalida"
            );
        }

        List<Partido> nuevos = new ArrayList<>();

        LocalDateTime fecha = fechaInicial;

        int indiceEstadio = 0;
        int indiceArbitro = 0;

        for (int i = 0; i < clubes.size(); i++) {

            for (int j = i + 1; j < clubes.size(); j++) {

                if (fecha.toLocalDate()
                        .isAfter(torneo.getFechaFin())) {

                    throw new IllegalStateException(
                            "No hay suficientes fechas"
                    );
                }

                Club local = clubes.get(i);
                Club visitante = clubes.get(j);

                Partido partido = new Partido(
                        fecha,
                        local,
                        visitante,

                        arbitros.get(
                                indiceArbitro % arbitros.size()
                        ),

                        arbitros.get(
                                (indiceArbitro + 1) % arbitros.size()
                        ),

                        arbitros.get(
                                (indiceArbitro + 2) % arbitros.size()
                        ),

                        torneo
                );

                Estadio estadio = estadios.get(
                        indiceEstadio % estadios.size()
                );

                partido.asignarEstadio(estadio);

                nuevos.add(partido);

                fecha = fecha.plusDays(3);

                indiceEstadio++;
                indiceArbitro++;
            }
        }

        for (Partido partido : nuevos) {
            torneo.programarPartido(partido);
        }
    }
}