package Ej3;

import java.sql.*;

public class Deportes {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/deportes";
        String usuario = "root";
        String contrasena = "root";

        try (Connection con = DriverManager.getConnection(url, usuario, contrasena)) {

            System.out.println("Conexión establecida correctamente.");

            crearClasificacion(con);
            insertarDatos(con);
            mostrarJugadores(con);
            mostrarPartidos(con);
            mostrarClasificacion(con);

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Crear la tabla clasificacion
    public static void crearClasificacion(Connection con) throws SQLException {

        String borrar = "DROP TABLE IF EXISTS clasificacion";

        String crear = "CREATE TABLE clasificacion ("
                + "id_clasificacion INT AUTO_INCREMENT PRIMARY KEY, "
                + "id_equipo INT, "
                + "posicion INT, "
                + "puntos INT, "
                + "FOREIGN KEY (id_equipo) REFERENCES equipos(id_equipo))";

        try (Statement st = con.createStatement()) {

            st.executeUpdate(borrar);
            st.executeUpdate(crear);

            System.out.println("Tabla clasificacion creada correctamente.");
        }
    }

    // Insertar los datos
    public static void insertarDatos(Connection con) throws SQLException {

        String sql = "INSERT INTO clasificacion (id_equipo, posicion, puntos) "
                + "VALUES (1, 1, 20), "
                + "(2, 2, 15), "
                + "(3, 3, 12), "
                + "(4, 4, 10), "
                + "(5, 5, 8)";

        try (Statement st = con.createStatement()) {

            st.executeUpdate(sql);

            System.out.println("Datos insertados correctamente.");
        }
    }

    // Mostrar jugadores del Equipo C
    public static void mostrarJugadores(Connection con) throws SQLException {

        String sql = "SELECT j.nombre_jugador, j.posicion, j.edad "
                + "FROM jugadores j "
                + "INNER JOIN equipos e ON j.id_equipo = e.id_equipo "
                + "WHERE e.nombre_equipo = 'Equipo C'";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n===== JUGADORES DEL EQUIPO C =====");

            while (rs.next()) {

                System.out.println(
                        "Nombre: " + rs.getString("nombre_jugador")
                                + " | Posición: " + rs.getString("posicion")
                                + " | Edad: " + rs.getInt("edad")
                );
            }
        }
    }

    // Mostrar resultados de los partidos
    public static void mostrarPartidos(Connection con) throws SQLException {

        String sql = "SELECT e1.nombre_equipo AS Local, "
                + "e2.nombre_equipo AS Visitante, "
                + "p.fecha_partido, p.resultado "
                + "FROM partidos p "
                + "INNER JOIN equipos e1 ON p.equipo_local_id = e1.id_equipo "
                + "INNER JOIN equipos e2 ON p.equipo_visitante_id = e2.id_equipo";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n===== RESULTADOS DE LOS PARTIDOS =====");

            while (rs.next()) {

                System.out.println(
                        rs.getString("Local") + " - "
                                + rs.getString("Visitante")
                                + " | Fecha: " + rs.getDate("fecha_partido")
                                + " | Resultado: " + rs.getString("resultado")
                );
            }
        }
    }

    // Mostrar clasificación actual
    public static void mostrarClasificacion(Connection con) throws SQLException {

        String sql = "SELECT c.posicion, e.nombre_equipo, c.puntos "
                + "FROM clasificacion c "
                + "INNER JOIN equipos e ON c.id_equipo = e.id_equipo "
                + "ORDER BY c.posicion";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n===== CLASIFICACIÓN ACTUAL =====");

            while (rs.next()) {

                System.out.println(
                        rs.getInt("posicion") + "º - "
                                + rs.getString("nombre_equipo")
                                + " | Puntos: " + rs.getInt("puntos")
                );
            }
        }
    }
}
