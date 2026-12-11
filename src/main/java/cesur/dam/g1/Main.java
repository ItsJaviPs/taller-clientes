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
    public static void main(String[] args) throws IOException {

        FicherosService ficherosService = new FicherosService();
        JdbcService jdbcService = new JdbcService();

        System.out.println("-".repeat(30) + " H1 leerClientes " + "-".repeat(30));
        List<ClienteJson> clientes = ficherosService.leerClientes(Path.of("clientes.json"));
        System.out.println("Clientes leídos: " + clientes.size());
        clientes.forEach(System.out::println);

        System.out.println("-".repeat(30) + " H2 generarAgenda " + "-".repeat(30));
        Path agenda = ficherosService.generarAgenda(clientes, LocalDate.of(2026, 1, 15));
        System.out.println("Fichero generado: " + agenda);
        System.out.println(Files.readString(agenda));

        Path agendaVacia = ficherosService.generarAgenda(clientes, LocalDate.of(2025, 3, 5));
        System.out.println("Fichero generado: " + agendaVacia);
        System.out.println(Files.readString(agendaVacia));

        System.out.println("-".repeat(30) + " H3 importarClientes " + "-".repeat(30));
        System.out.println("Primera importación, clientes insertados: " + jdbcService.importarClientes(clientes));
        System.out.println("Segunda importación, clientes insertados: " + jdbcService.importarClientes(clientes));

        System.out.println("-".repeat(30) + " H4 registrarCita " + "-".repeat(30));
        System.out.println("Cita para el cliente 1: " + jdbcService.registrarCita(1, LocalDate.of(2026, 12, 11), "Revisión de frenos", new BigDecimal("120.00")));
        System.out.println("Cita para el cliente 999: " + jdbcService.registrarCita(999, LocalDate.of(2026, 12, 11), "Cambio de aceite", new BigDecimal("60.00")));

        System.out.println("-".repeat(30) + " H5 facturacionPorCliente " + "-".repeat(30));
        jdbcService.facturacionPorCliente()
                .forEach((id, total) -> System.out.println("Cliente " + id + ": " + total + " €"));

        ClienteRepository clienteRepo = new ClienteRepository(SessionFactoryProvider.getSessionFactory());
        CitaRepository citaRepo = new CitaRepository(SessionFactoryProvider.getSessionFactory());
        HibernateService hibernateService = new HibernateService(
                SessionFactoryProvider.getSessionFactory(),
                clienteRepo,
                citaRepo
        );

        System.out.println("-".repeat(30) + " H6 guardarClienteConCitas " + "-".repeat(30));
        Cliente nuevo = new Cliente();
        nuevo.setNombre("Autoescuela Rueda");
        nuevo.setTipo("Empresa");
        nuevo.setFechaAlta(LocalDate.of(2023, 5, 10));
        nuevo.setPersonaContacto("Laura Rueda");
        nuevo.setTelefonoContacto("611222333");

        Cita c1 = new Cita();
        c1.setFecha(LocalDate.of(2026, 10, 3));
        c1.setMotivo("Cambio de neumáticos");
        c1.setImporte(new BigDecimal("320.00"));
        nuevo.addCita(c1);

        Cita c2 = new Cita();
        c2.setFecha(LocalDate.of(2026, 11, 20));
        c2.setMotivo("Revisión ITV");
        c2.setImporte(new BigDecimal("85.00"));
        nuevo.addCita(c2);

        hibernateService.guardarClienteConCitas(nuevo);
        System.out.println("Cliente guardado con id " + nuevo.getId() + " y " + nuevo.getCitas().size() + " citas");

                System.out.println("-".repeat(30) + " H7 buscarFichaCompleta " + "-".repeat(30));
        var ficha = hibernateService.buscarFichaCompleta(nuevo.getId());
        if (ficha.isEmpty()) System.out.println("Cliente no existe");
        else System.out.println(ficha.get());

        var noExiste = hibernateService.buscarFichaCompleta(999);
        if (noExiste.isEmpty()) System.out.println("Cliente no existe");
        else System.out.println(noExiste.get());
               System.out.println("-".repeat(30) + " H8 moverCita " + "-".repeat(30));
        System.out.println("Mover cita " + c1.getId() + " al cliente 1: " + hibernateService.moverCita(c1.getId(), 1));
        System.out.println("Mover cita 999: " + hibernateService.moverCita(999, 1));
        System.out.println("Mover al cliente 999: " + hibernateService.moverCita(c1.getId(), 999));
        System.out.println(hibernateService.buscarFichaCompleta(nuevo.getId()).get());
        System.out.println(hibernateService.buscarFichaCompleta(1).get());
               System.out.println("-".repeat(30) + " H9 citasCaras " + "-".repeat(30));
        hibernateService.citasCaras(new BigDecimal("200")).forEach(cita ->
                System.out.println(cita.getFecha() + " | " + cita.getMotivo() + " | " + cita.getImporte() + " € | "
                        + cita.getCliente().getNombre() + " | " + cita.getCliente().getPersonaContacto()));
        SessionFactoryProvider.getSessionFactory().close();
    }
}