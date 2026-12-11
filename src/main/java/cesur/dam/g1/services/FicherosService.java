package cesur.dam.g1.services;

import cesur.dam.g1.records.ClienteJson;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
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
}