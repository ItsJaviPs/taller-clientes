package cesur.dam.g1.services;

import cesur.dam.g1.records.CitaJson;
import cesur.dam.g1.records.ClienteJson;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Properties;
import java.util.LinkedHashMap;
import java.util.Map;

public class JdbcService {

    private final String url;
    private final String user;
    private final String password;

    public JdbcService() {
        Properties props = new Properties();
        try (InputStream in = JdbcService.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("No se encuentra db.properties");
            }
            props.load(in);
        } catch (IOException e) {
            throw new RuntimeException("Error al leer db.properties", e);
        }
        this.url = props.getProperty("db.url");
        this.user = props.getProperty("db.user");
        this.password = props.getProperty("db.password");
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public int importarClientes(List<ClienteJson> clientes) {
        String sqlExiste = "SELECT COUNT(*) FROM cliente WHERE nombre = ? AND persona_contacto = ?";
        String sqlCliente = "INSERT INTO cliente (nombre, tipo, fecha_alta, persona_contacto, telefono_contacto, ultima_cita) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlCita = "INSERT INTO cita (fecha, motivo, importe, cliente_id) VALUES (?, ?, ?, ?)";
        int insertados = 0;

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psExiste = conn.prepareStatement(sqlExiste);
                 PreparedStatement psCliente = conn.prepareStatement(sqlCliente, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psCita = conn.prepareStatement(sqlCita)) {

                for (ClienteJson cliente : clientes) {
                    psExiste.setString(1, cliente.nombre());
                    psExiste.setString(2, cliente.personaContacto());
                    try (ResultSet rs = psExiste.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) > 0) {
                            continue;
                        }
                    }

                    List<CitaJson> citas = cliente.citas() == null ? List.of() : cliente.citas();
                    LocalDate ultimaCita = citas.stream()
                            .map(CitaJson::fecha)
                            .max(Comparator.naturalOrder())
                            .orElse(null);

                    psCliente.setString(1, cliente.nombre());
                    psCliente.setString(2, cliente.tipo());
                    psCliente.setDate(3, toSqlDate(cliente.fechaAlta()));
                    psCliente.setString(4, cliente.personaContacto());
                    psCliente.setString(5, cliente.telefonoContacto());
                    psCliente.setDate(6, toSqlDate(ultimaCita));
                    psCliente.executeUpdate();

                    int idCliente;
                    try (ResultSet keys = psCliente.getGeneratedKeys()) {
                        keys.next();
                        idCliente = keys.getInt(1);
                    }

                    for (CitaJson cita : citas) {
                        psCita.setDate(1, Date.valueOf(cita.fecha()));
                        psCita.setString(2, cita.motivo());
                        psCita.setBigDecimal(3, cita.importe());
                        psCita.setInt(4, idCliente);
                        psCita.executeUpdate();
                    }
                    insertados++;
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al importar clientes", e);
        }
        return insertados;
    }

    public boolean registrarCita(Integer idCliente, LocalDate fecha, String motivo, BigDecimal importe) {
        String sqlActualizar = "UPDATE cliente SET ultima_cita = ? WHERE id = ?";
        String sqlCita = "INSERT INTO cita (fecha, motivo, importe, cliente_id) VALUES (?, ?, ?, ?)";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psActualizar = conn.prepareStatement(sqlActualizar);
                 PreparedStatement psCita = conn.prepareStatement(sqlCita)) {

                psActualizar.setDate(1, Date.valueOf(fecha));
                psActualizar.setInt(2, idCliente);
                if (psActualizar.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }

                psCita.setDate(1, Date.valueOf(fecha));
                psCita.setString(2, motivo);
                psCita.setBigDecimal(3, importe);
                psCita.setInt(4, idCliente);
                psCita.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar la cita", e);
        }
    }

        public Map<Integer, BigDecimal> facturacionPorCliente() {
        String sql = "SELECT c.id, COALESCE(SUM(ci.importe), 0) AS total "
                + "FROM cliente c LEFT JOIN cita ci ON ci.cliente_id = c.id "
                + "GROUP BY c.id ORDER BY c.id";
        Map<Integer, BigDecimal> facturacion = new LinkedHashMap<>();

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                facturacion.put(rs.getInt("id"), rs.getBigDecimal("total"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al calcular la facturación", e);
        }
        return facturacion;
    }
    private Date toSqlDate(LocalDate fecha) {
        return fecha == null ? null : Date.valueOf(fecha);
    }
}