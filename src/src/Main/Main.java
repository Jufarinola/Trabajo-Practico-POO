package Main;

import Club.Club;
import Contrato.Contrato;
import Controladores.ControladorPartidos;
import Estadio.Estadio;
import Interfaz.VentanaPrincipal;
import Persona.Arbitro;
import Persona.Jugador;
import Torneo.Torneo;

import javax.swing.SwingUtilities;
import java.time.LocalDate;
import java.util.*;

import Archivos.ArchivoPartidos;

public class Main {

    public static void main(String[] args) {

        // CREAR CLUBES

        Club boca = new Club(
                "Boca Juniors", "1905", "Buenos Aires", "0"
        );

        Club river = new Club(
                "River Plate", "1901", "Buenos Aires", "0"
        );

        Club racing = new Club(
                "Racing Club", "1903", "Avellaneda", "0"
        );

        List<Club> clubes = Arrays.asList(
                boca, river, racing
        );

        // CREAR JUGADORES

        Date nacimiento = new Date();

        Jugador martin = new Jugador(
                "10000001", "Martin", "Perez", nacimiento,
                "Delantero", "9", 1000000.0, 0, 0
        );

        Jugador juan = new Jugador(
                "10000002", "Juan", "Gomez", nacimiento,
                "Delantero", "10", 900000.0, 0, 0
        );

        Jugador lucas = new Jugador(
                "10000003", "Lucas", "Lopez", nacimiento,
                "Delantero", "11", 800000.0, 0, 0
        );

        Jugador tomas = new Jugador(
                "10000004", "Tomas", "Diaz", nacimiento,
                "Mediocampista", "8", 700000.0, 0, 0
        );

        List<Jugador> jugadores = Arrays.asList(
                martin, juan, lucas, tomas
        );

        // CONTRATAR JUGADORES

        contratar(martin, boca);
        contratar(juan, river);
        contratar(lucas, racing);
        contratar(tomas, boca);

        // CREAR TORNEO

        Torneo torneo = new Torneo(
                "Liga FutbolStats 2026",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 12, 31)
        );

        // INSCRIBIR CLUBES

        for (Club club : clubes) {

            torneo.inscribirClub(club);
        }

        // CREAR ARBITROS

        Arbitro principal = new Arbitro(
                "20000001", "Carlos", "Ruiz",
                nacimiento, "Primera", "AFA"
        );

        Arbitro asistente1 = new Arbitro(
                "20000002", "Pedro", "Sosa",
                nacimiento, "Primera", "AFA"
        );

        Arbitro asistente2 = new Arbitro(
                "20000003", "Diego", "Vega",
                nacimiento, "Primera", "AFA"
        );

        List<Arbitro> arbitros = Arrays.asList(
                principal,
                asistente1,
                asistente2
        );

        // CREAR ESTADIOS

        Estadio bombonera = new Estadio(
                "La Bombonera",
                54000,
                "Buenos Aires",
                "Templado",
                "Cesped"
        );

        Estadio monumental = new Estadio(
                "Monumental",
                84000,
                "Buenos Aires",
                "Templado",
                "Cesped"
        );

        Estadio cilindro = new Estadio(
                "Cilindro de Avellaneda",
                51000,
                "Avellaneda",
                "Templado",
                "Cesped"
        );

        List<Estadio> estadios = Arrays.asList(
                bombonera,
                monumental,
                cilindro
        );

        // INICIAR TORNEO

        torneo.iniciarTorneo();

        // RECUPERAR PARTIDOS GUARDADOS

        ArchivoPartidos archivoPartidos = new ArchivoPartidos();

        archivoPartidos.cargarPartidos(
                torneo,
                jugadores,
                arbitros,
                estadios
        );

        // CREAR CONTROLADOR

        ControladorPartidos controlador =
                new ControladorPartidos(
                        torneo,
                        jugadores,
                        arbitros,
                        estadios
                );

        // ABRIR INTERFAZ GRAFICA

        SwingUtilities.invokeLater(() -> {

            VentanaPrincipal.main(controlador);

        });
    }

    // CONTRATAR JUGADOR

    private static void contratar(
            Jugador jugador, Club club) {

        Contrato contrato = new Contrato(
                new Date(0),
                new Date(4102444800000L),
                club,
                jugador
        );

        jugador.agregarContrato(contrato);

        club.agregarContrato(contrato);
    }
}