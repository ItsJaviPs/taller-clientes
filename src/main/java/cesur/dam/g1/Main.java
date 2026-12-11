package cesur.dam.g1;

import cesur.dam.g1.records.ClienteJson;
import cesur.dam.g1.services.FicherosService;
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
    }
}