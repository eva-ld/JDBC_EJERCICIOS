package Ej5;

import java.sql.*;
import java.util.Scanner;

public class MAtricula {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/matricula";
        String usuario = "root";
        String contrasena = "root";

        try (Connection con = DriverManager.getConnection(url, usuario, contrasena)) {

            System.out.println("Conexión establecida correctamente.");

            int opcion;

            do {
                System.out.println("\n       MENÚ MATRÍCULA         ");
                System.out.println("1. Dar de alta un alumno");
                System.out.println("2. Buscar alumno");
                System.out.println("3. Eliminar alumno");
                System.out.println("4. Matricular alumno en asignaturas");
                System.out.println("5. Consultar asignaturas de un alumno");
                System.out.println("0. Salir");

                opcion = pedirNumero("Elige una opción: ");

                try {
                    switch (opcion) {
                        case 1:
                            crearAlumno(con);
                            break;
                        case 2:
                            buscarAlumno(con);
                            break;
                        case 3:
                            eliminarAlumno(con);
                            break;
                        case 4:
                            matricularAlumno(con);
                            break;
                        case 5:
                            consultarAsignaturas(con);
                            break;
                        case 0:
                            System.out.println("Fin del programa.");
                            break;
                        default:
                            System.out.println("Opción incorrecta.");
                    }

                } catch (SQLException e) {
                    System.out.println("Error SQL: " + e.getMessage());
                }

            } while (opcion != 0);

        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
    }

    // Pedir un número y controlar que sea correcto
    public static int pedirNumero(String mensaje) {

        while (true) {
            System.out.print(mensaje);

            try {
                return Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Error: introduce un número entero.");
            }
        }
    }

    // Pedir un texto que no esté vacío
    public static String pedirTexto(String mensaje) {

        String texto;

        do {
            System.out.print(mensaje);
            texto = sc.nextLine().trim();

            if (texto.isEmpty()) {
                System.out.println("Este campo no puede estar vacío.");
            }

        } while (texto.isEmpty());

        return texto;
    }

    // Comprobar si existe un alumno
    public static boolean existeAlumno(Connection con, int id) throws SQLException {

        String sql = "SELECT * FROM alumnos WHERE id_alumno = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Comprobar si existe una asignatura
    public static boolean existeAsignatura(Connection con, int id) throws SQLException {

        String sql = "SELECT * FROM asignaturas WHERE id_asignatura = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // 1. Dar de alta un alumno
    public static void crearAlumno(Connection con) throws SQLException {

        System.out.println("\n===== NUEVO ALUMNO =====");

        int id = pedirNumero("ID del alumno: ");
        String apellidos = pedirTexto("Apellidos: ");
        String nombre = pedirTexto("Nombre: ");
        int curso = pedirNumero("Curso: ");
        int titulacion = pedirNumero("Titulación: ");

        // Comprobar que los datos sean válidos
        if (id <= 0 || curso <= 0 || titulacion <= 0
                || apellidos.length() > 24 || nombre.length() > 18) {

            System.out.println("Error: datos incorrectos.");
            return;
        }

        if (existeAlumno(con, id)) {
            System.out.println("Error: ya existe un alumno con ese ID.");
            return;
        }

        String sql = "INSERT INTO alumnos "
                + "(id_alumno, apellidos, nombre, curso, titulacion) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setString(2, apellidos);
            ps.setString(3, nombre);
            ps.setInt(4, curso);
            ps.setInt(5, titulacion);

            ps.executeUpdate();

            System.out.println("Alumno añadido correctamente.");
        }
    }

    // 2. Buscar alumno
    public static void buscarAlumno(Connection con) throws SQLException {

        int id = pedirNumero("Introduce el ID del alumno: ");

        String sql = "SELECT * FROM alumnos WHERE id_alumno = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    System.out.println("\n===== DATOS DEL ALUMNO =====");

                    System.out.println("ID: " + rs.getInt("id_alumno"));
                    System.out.println("Nombre: " + rs.getString("nombre"));
                    System.out.println("Apellidos: " + rs.getString("apellidos"));
                    System.out.println("Curso: " + rs.getInt("curso"));
                    System.out.println("Titulación: " + rs.getInt("titulacion"));

                } else {
                    System.out.println("No existe ningún alumno con ese ID.");
                }
            }
        }
    }

    // 3. Eliminar alumno
    public static void eliminarAlumno(Connection con) throws SQLException {

        int id = pedirNumero("Introduce el ID del alumno que quieres eliminar: ");

        if (!existeAlumno(con, id)) {
            System.out.println("Error: el alumno no existe.");
            return;
        }

        String sql = "DELETE FROM alumnos WHERE id_alumno = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            ps.executeUpdate();

            System.out.println("Alumno eliminado correctamente.");
        }
    }

    // Comprobar si ya está matriculado
    public static boolean estaMatriculado(Connection con, int alumno, int asignatura)
            throws SQLException {

        String sql = "SELECT * FROM alumnos_asignaturas "
                + "WHERE id_alumno = ? AND id_asignatura = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, alumno);
            ps.setInt(2, asignatura);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // 4. Matricular un alumno en varias asignaturas
    public static void matricularAlumno(Connection con) throws SQLException {

        int id = pedirNumero("Introduce el ID del alumno: ");

        if (!existeAlumno(con, id)) {
            System.out.println("Error: el alumno no existe.");
            return;
        }

        int cantidad = pedirNumero("¿En cuántas asignaturas quieres matricularlo?: ");

        if (cantidad <= 0) {
            System.out.println("La cantidad debe ser mayor que cero.");
            return;
        }

        int[] asignaturas = new int[cantidad];

        // Pedir y comprobar todas las asignaturas
        for (int i = 0; i < cantidad; i++) {

            int codigo = pedirNumero("ID de la asignatura " + (i + 1) + ": ");

            if (!existeAsignatura(con, codigo)) {
                System.out.println("Error: esa asignatura no existe.");
                return;
            }

            if (estaMatriculado(con, id, codigo)) {
                System.out.println("Error: el alumno ya está matriculado en esa asignatura.");
                return;
            }

            // Comprobar que no se repita dentro de la lista
            for (int j = 0; j < i; j++) {

                if (asignaturas[j] == codigo) {
                    System.out.println("Error: has repetido una asignatura.");
                    return;
                }
            }

            asignaturas[i] = codigo;
        }

        String sql = "INSERT INTO alumnos_asignaturas "
                + "(id_alumno, id_asignatura, cursada) VALUES (?, ?, ?)";

        // Guardar todas las matrículas juntas
        try {
            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                for (int codigo : asignaturas) {

                    ps.setInt(1, id);
                    ps.setInt(2, codigo);
                    ps.setBoolean(3, false);

                    ps.executeUpdate();
                }
            }

            con.commit();

            System.out.println("Alumno matriculado correctamente.");

        } catch (SQLException e) {

            con.rollback();
            throw e;

        } finally {
            con.setAutoCommit(true);
        }
    }

    // 5. Consultar asignaturas de un alumno
    public static void consultarAsignaturas(Connection con) throws SQLException {

        int id = pedirNumero("Introduce el ID del alumno: ");

        if (!existeAlumno(con, id)) {
            System.out.println("Error: el alumno no existe.");
            return;
        }

        // Mostrar todos los datos del alumno
        String alumnoSQL = "SELECT * FROM alumnos WHERE id_alumno = ?";

        try (PreparedStatement ps = con.prepareStatement(alumnoSQL)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    System.out.println("\n===== DATOS DEL ALUMNO =====");
                    System.out.println("ID: " + rs.getInt("id_alumno"));
                    System.out.println("Nombre: " + rs.getString("nombre"));
                    System.out.println("Apellidos: " + rs.getString("apellidos"));
                    System.out.println("Curso: " + rs.getInt("curso"));
                    System.out.println("Titulación: " + rs.getInt("titulacion"));
                }
            }
        }

        // Mostrar asignaturas en las que está matriculado
        String cursa = "SELECT a.id_asignatura, a.nombre "
                + "FROM asignaturas a "
                + "INNER JOIN alumnos_asignaturas aa "
                + "ON a.id_asignatura = aa.id_asignatura "
                + "WHERE aa.id_alumno = ?";

        System.out.println("\n===== ASIGNATURAS QUE CURSA =====");

        try (PreparedStatement ps = con.prepareStatement(cursa)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                boolean hayAsignaturas = false;

                while (rs.next()) {
                    System.out.println(
                            rs.getInt("id_asignatura") + " - "
                                    + rs.getString("nombre")
                    );
                    hayAsignaturas = true;
                }

                if (!hayAsignaturas) {
                    System.out.println("No está matriculado en ninguna asignatura.");
                }
            }
        }

        // Mostrar asignaturas en las que NO está matriculado
        String noCursa = "SELECT id_asignatura, nombre "
                + "FROM asignaturas "
                + "WHERE id_asignatura NOT IN "
                + "(SELECT id_asignatura FROM alumnos_asignaturas "
                + "WHERE id_alumno = ?)";

        System.out.println("\n===== ASIGNATURAS QUE NO CURSA =====");

        try (PreparedStatement ps = con.prepareStatement(noCursa)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                boolean hayAsignaturas = false;

                while (rs.next()) {
                    System.out.println(
                            rs.getInt("id_asignatura") + " - "
                                    + rs.getString("nombre")
                    );
                    hayAsignaturas = true;
                }

                if (!hayAsignaturas) {
                    System.out.println("Está matriculado en todas las asignaturas.");
                }
            }
        }
    }
}
