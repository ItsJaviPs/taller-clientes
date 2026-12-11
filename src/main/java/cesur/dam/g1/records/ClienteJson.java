package cesur.dam.g1.records;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ClienteJson(
        String nombre,
        String tipo,
        LocalDate fechaAlta,
        String personaContacto,
        String telefonoContacto,
        List<CitaJson> citas
) {
}