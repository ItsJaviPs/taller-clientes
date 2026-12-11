package cesur.dam.g1.services;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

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
}