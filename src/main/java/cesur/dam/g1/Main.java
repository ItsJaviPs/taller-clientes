package cesur.dam.g1;

import cesur.dam.g1.models.Cita;
import cesur.dam.g1.models.Cliente;
import cesur.dam.g1.records.ClienteJson;
import cesur.dam.g1.repositories.CitaRepository;
import cesur.dam.g1.repositories.ClienteRepository;
import cesur.dam.g1.services.FicherosService;
import cesur.dam.g1.services.HibernateService;
import cesur.dam.g1.services.JdbcService;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class Main {

    private static final FicherosService ficherosService = new FicherosService();
    private static final JdbcService jdbcService = new JdbcService();
    private static HibernateService hibernateService;

    private static List<ClienteJson> clientes;
    private static Cliente nuevo;
    private static Cita citaAMover;

    public static void main(String[] args) throws IOException {
        h1LeerClientes();
        h2GenerarAgenda();
        h3ImportarClientes();
        h4RegistrarCita();
        h5FacturacionPorCliente();

        hibernateService = new HibernateService(
                SessionFactoryProvider.getSessionFactory(),
                new ClienteRepository(SessionFactoryProvider.getSessionFactory()),
                new CitaRepository(SessionFactoryProvider.getSessionFactory())
        );

        h6GuardarClienteConCitas();
        h7BuscarFichaCompleta();
        h8MoverCita();
        h9CitasCaras();

        SessionFactoryProvider.getSessionFactory().close();
    }

    private static void titulo(String texto) {
        System.out.println();
        System.out.println("=== " + texto + " ===");
    }

    private static void h1LeerClientes() {
        titulo("H1 leerClientes");
        clientes = ficherosService.leerClientes(Path.of("clientes.json"));
        System.out.println("Clientes leídos: " + clientes.size());
        clientes.forEach(c -> System.out.println(c.nombre() + " (" + c.tipo() + "), contacto: "
                + c.personaContacto() + ", citas: " + c.citas().size()));

        System.out.println("-- Caso límite: fichero inexistente --");
        try {
            ficherosService.leerClientes(Path.of("no_existe.json"));
        } catch (RuntimeException e) {
            System.out.println("Error esperado: " + e.getMessage());
        }
    }

    private static void h2GenerarAgenda() throws IOException {
        titulo("H2 generarAgenda");
        Path agenda = ficherosService.generarAgenda(clientes, LocalDate.of(2026, 1, 15));
        System.out.println("Fichero generado: " + agenda);
        System.out.println(Files.readString(agenda));

        System.out.println("-- Caso límite: día sin citas --");
        Path agendaVacia = ficherosService.generarAgenda(clientes, LocalDate.of(2025, 3, 5));
        System.out.println("Fichero generado: " + agendaVacia);
        System.out.println(Files.readString(agendaVacia));
    }

    private static void h3ImportarClientes() {
        titulo("H3 importarClientes");
        System.out.println("Primera importación, clientes insertados: " + jdbcService.importarClientes(clientes));
        System.out.println("-- Caso límite: importar dos veces --");
        System.out.println("Segunda importación, clientes insertados: " + jdbcService.importarClientes(clientes));
    }

    private static void h4RegistrarCita() {
        titulo("H4 registrarCita");
        System.out.println("Cita registrada para el cliente 1: "
                + jdbcService.registrarCita(1, LocalDate.of(2026, 12, 11), "Revisión de frenos", new BigDecimal("120.00")));
        System.out.println("-- Caso límite: cliente inexistente --");
        System.out.println("Cita registrada para el cliente 999: "
                + jdbcService.registrarCita(999, LocalDate.of(2026, 12, 11), "Cambio de aceite", new BigDecimal("60.00")));
    }

    private static void h5FacturacionPorCliente() {
        titulo("H5 facturacionPorCliente");
        jdbcService.facturacionPorCliente()
                .forEach((id, total) -> System.out.println("Cliente " + id + ": " + total + " €"));
    }

    private static void h6GuardarClienteConCitas() {
        titulo("H6 guardarClienteConCitas");
        nuevo = new Cliente();
        nuevo.setNombre("Autoescuela Rueda");
        nuevo.setTipo("Empresa");
        nuevo.setFechaAlta(LocalDate.of(2023, 5, 10));
        nuevo.setPersonaContacto("Laura Rueda");
        nuevo.setTelefonoContacto("611222333");

        citaAMover = new Cita();
        citaAMover.setFecha(LocalDate.of(2026, 10, 3));
        citaAMover.setMotivo("Cambio de neumáticos");
        citaAMover.setImporte(new BigDecimal("320.00"));
        nuevo.addCita(citaAMover);

        Cita c2 = new Cita();
        c2.setFecha(LocalDate.of(2026, 11, 20));
        c2.setMotivo("Revisión ITV");
        c2.setImporte(new BigDecimal("85.00"));
        nuevo.addCita(c2);

        hibernateService.guardarClienteConCitas(nuevo);
        System.out.println("Cliente guardado con id " + nuevo.getId() + " y " + nuevo.getCitas().size() + " citas");
    }

    private static void h7BuscarFichaCompleta() {
        titulo("H7 buscarFichaCompleta");
        var ficha = hibernateService.buscarFichaCompleta(nuevo.getId());
        if (ficha.isEmpty()) System.out.println("Cliente no existe");
        else System.out.println(ficha.get());

        System.out.println("-- Caso límite: cliente inexistente --");
        var noExiste = hibernateService.buscarFichaCompleta(999);
        if (noExiste.isEmpty()) System.out.println("Cliente no existe");
        else System.out.println(noExiste.get());
    }

    private static void h8MoverCita() {
        titulo("H8 moverCita");
        System.out.println("Mover cita " + citaAMover.getId() + " al cliente 1: "
                + hibernateService.moverCita(citaAMover.getId(), 1));
        System.out.println("-- Caso límite: cita inexistente --");
        System.out.println("Mover cita 999: " + hibernateService.moverCita(999, 1));
        System.out.println("-- Caso límite: cliente destino inexistente --");
        System.out.println("Mover al cliente 999: " + hibernateService.moverCita(citaAMover.getId(), 999));
        System.out.println(hibernateService.buscarFichaCompleta(nuevo.getId()).get());
        System.out.println(hibernateService.buscarFichaCompleta(1).get());
    }

    private static void h9CitasCaras() {
        titulo("H9 citasCaras");
        hibernateService.citasCaras(new BigDecimal("200")).forEach(cita ->
                System.out.println(cita.getFecha() + " | " + cita.getMotivo() + " | " + cita.getImporte() + " € | "
                        + cita.getCliente().getNombre() + " | " + cita.getCliente().getPersonaContacto()));
    }
}