package cesur.dam.g1.records;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CitaJson(LocalDate fecha, String motivo, BigDecimal importe) {
}