package cesur.dam.g1;

import cesur.dam.g1.records.ClienteJson;
import cesur.dam.g1.services.FicherosService;

import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) {

        FicherosService ficherosService = new FicherosService();

        System.out.println("-".repeat(30) + " H1 leerClientes " + "-".repeat(30));
        List<ClienteJson> clientes = ficherosService.leerClientes(Path.of("clientes.json"));
        System.out.println("Clientes leídos: " + clientes.size());
        clientes.forEach(System.out::println);
    }
}