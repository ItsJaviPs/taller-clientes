package cesur.dam.g1.services;

import cesur.dam.g1.records.ClienteJson;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class FicherosService {

    private final ObjectMapper mapper;

    public FicherosService() {
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
    }

    public List<ClienteJson> leerClientes(Path ruta) {
        try {
            ClienteJson[] clientes = mapper.readValue(ruta.toFile(), ClienteJson[].class);
            return Arrays.asList(clientes);
        } catch (IOException e) {
            throw new RuntimeException("Error al leer el fichero " + ruta, e);
        }
    }

    public Path generarAgenda(List<ClienteJson> clientes, LocalDate fecha) {
        List<String> lineas = new ArrayList<>();

        clientes.stream()
                .filter(cliente -> cliente.citas() != null)
                .sorted(Comparator.comparing(ClienteJson::nombre))
                .forEach(cliente -> cliente.citas().stream()
                        .filter(cita -> cita.fecha().equals(fecha))
                        .forEach(cita -> lineas.add(cliente.nombre() + " - " + cita.motivo())));

        Path ruta = Path.of("agenda_" + fecha + ".txt");

        try (BufferedWriter writer = Files.newBufferedWriter(ruta)) {
            writer.write("AGENDA DEL " + fecha);
            writer.newLine();
            writer.write("=".repeat(20));
            writer.newLine();
            if (lineas.isEmpty()) {
                writer.write("No hay citas para este día");
                writer.newLine();
            } else {
                for (String linea : lineas) {
                    writer.write(linea);
                    writer.newLine();
                }
            }
            writer.newLine();
            writer.write("Total de citas: " + lineas.size());
            writer.newLine();
        } catch (IOException e) {
            throw new RuntimeException("Error al escribir el fichero " + ruta, e);
        }

        return ruta;
    }
}