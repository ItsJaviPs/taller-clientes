# taller-clientes

Aplicación Java para un taller mecánico que gestiona sus clientes y las citas que concierta con ellos. Lee los datos de `clientes.json`, genera la agenda de un día, los guarda en MySQL con JDBC y permite consultar y corregir las citas con Hibernate.

## Tecnologías

- Java 21 y Maven
- Jackson 2.18.2 (+ `jackson-datatype-jsr310` para las fechas)
- JDBC con `DriverManager` y conector `mysql-connector-j` 9.1.0
- Hibernate 6.6.1.Final
- Lombok 1.18.34
- MySQL 8.4 en Docker

## Estructura

```text
src/main/java/cesur/dam/g1
 ├ Main.java                      # prueba las historias H1 a H9 en orden
 ├ SessionFactoryProvider.java    # SessionFactory único (Singleton)
 ├ records/      ClienteJson, CitaJson
 ├ models/       Cliente, Cita (entidades, relación 1 a N bidireccional)
 ├ repositories/ Repository (interfaz), ClienteRepository, CitaRepository
 └ services/     FicherosService, JdbcService, HibernateService
src/main/resources
 ├ db.properties        # conexión JDBC
 └ hibernate.cfg.xml    # conexión y mapeo de Hibernate
taller_clientes.sql     # esquema de la base de datos
clientes.json           # datos de partida
agenda_<fecha>.txt      # ficheros generados por H2
```

## Puesta en marcha

1. Arrancar MySQL con Docker:
   ```bash
   docker run --name mysql-taller -e MYSQL_ROOT_PASSWORD=root -p 3306:3306 -d mysql:8.4
   ```
2. Crear la base de datos vacía:
   ```bash
   docker exec -i mysql-taller mysql -uroot -proot < taller_clientes.sql
   ```
3. Compilar con `mvn clean compile` y ejecutar la clase `Main`.

## Historias de usuario

| Historia | Servicio | Método |
|---|---|---|
| H1 | FicherosService | `leerClientes` |
| H2 | FicherosService | `generarAgenda` |
| H3 | JdbcService | `importarClientes` |
| H4 | JdbcService | `registrarCita` |
| H5 | JdbcService | `facturacionPorCliente` |
| H6 | HibernateService | `guardarClienteConCitas` |
| H7 | HibernateService | `buscarFichaCompleta` |
| H8 | HibernateService | `moverCita` |
| H9 | HibernateService | `citasCaras` |