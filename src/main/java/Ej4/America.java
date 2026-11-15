package Ej4;

import java.sql.*;
import java.util.Scanner;

public class America {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/America";
        String usuario = "root";
        String contrasena = "root";

        try (Connection con = DriverManager.getConnection(url, usuario, contrasena)) {

            System.out.println("Conexión establecida correctamente.");

            // APARTADO 1
            crearTabla(con);
            actualizarEdad(con);
            mostrarTabla(con);

            // APARTADO 2
            int opcion;

            do {
                System.out.println("\n           MENÚ AMÉRICA           ");
                System.out.println("1. Consultar edad por nombre");
                System.out.println("2. Listar personas de una edad");
                System.out.println("3. Listar personas alfabéticamente");
                System.out.println("4. Insertar persona");
                System.out.println("5. Salir");
                System.out.print("Elige una opción: ");

                try {
                    opcion = Integer.parseInt(sc.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Introduce un número válido.");
                    opcion = -1;
                    continue;
                }

                try {
                    switch (opcion) {
                        case 1:
                            consultarEdad(con);
                            break;
                        case 2:
                            listarPorEdad(con);
                            break;
                        case 3:
                            listarAlfabeticamente(con);
                            break;
                        case 4:
                            insertarPersona(con);
                            break;
                        case 5:
                            System.out.println("Fin del programa.");
                            break;
                        default:
                            System.out.println("Opción incorrecta.");
                    }
                } catch (SQLException e) {
                    System.out.println("Error SQL: " + e.getMessage());
                } catch (NumberFormatException e) {
                    System.out.println("Debes introducir un número válido.");
                }

            } while (opcion != 5);

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // APARTADO 1: Crear la tabla PersonasPaises
    public static void crearTabla(Connection con) throws SQLException {

        String borrar = "DROP TABLE IF EXISTS PersonasPaises";

        String crear = "CREATE TABLE PersonasPaises AS "
                + "SELECT p.Id, p.Nombre, p.Apellido, p.Edad, "
                + "a.Nombre AS NombrePais, "
                + "a.Tamanio AS Tamano "
                + "FROM Persona p "
                + "INNER JOIN Pais a ON p.Pais = a.Id";

        try (Statement st = con.createStatement()) {

            st.executeUpdate(borrar);
            st.executeUpdate(crear);

            System.out.println("Tabla PersonasPaises creada correctamente.");
        }
    }

    // APARTADO 1: Sumar un año a las personas de Costa Rica
    public static void actualizarEdad(Connection con) throws SQLException {

        String sql = "UPDATE PersonasPaises "
                + "SET Edad = Edad + 1 "
                + "WHERE NombrePais = 'Costa Rica'";

        try (Statement st = con.createStatement()) {

            int filas = st.executeUpdate(sql);

            System.out.println("Personas actualizadas: " + filas);
        }
    }

    // APARTADO 1: Mostrar PersonasPaises
    public static void mostrarTabla(Connection con) throws SQLException {

        String sql = "SELECT * FROM PersonasPaises";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\nPERSONAS Y PAÍSES          \n");

            while (rs.next()) {

                System.out.println(
                        rs.getInt("Id") + " | "
                                + rs.getString("Nombre") + " | "
                                + rs.getString("Apellido") + " | "
                                + rs.getInt("Edad") + " años | "
                                + rs.getString("NombrePais") + " | "
                                + rs.getString("Tamano")
                );
            }
        }
    }

    // OPCIÓN 1: Consultar la edad de una persona
    public static void consultarEdad(Connection con) throws SQLException {

        System.out.print("Introduce el nombre: ");
        String nombre = sc.nextLine();

        String sql = "SELECT Nombre, Apellido, Edad "
                + "FROM Persona WHERE Nombre = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nombre);

            try (ResultSet rs = ps.executeQuery()) {

                boolean encontrado = false;

                while (rs.next()) {

                    System.out.println(
                            rs.getString("Nombre") + " "
                                    + rs.getString("Apellido") + " tiene "
                                    + rs.getInt("Edad") + " años."
                    );

                    encontrado = true;
                }

                if (!encontrado) {
                    System.out.println("No se ha encontrado esa persona.");
                }
            }
        }
    }

    // OPCIÓN 2: Listar personas de una edad
    public static void listarPorEdad(Connection con) throws SQLException {

        System.out.print("Introduce la edad: ");
        int edad = Integer.parseInt(sc.nextLine());

        String sql = "SELECT * FROM Persona WHERE Edad = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, edad);

            try (ResultSet rs = ps.executeQuery()) {

                boolean encontrado = false;

                System.out.println("\n===== PERSONAS DE " + edad + " AÑOS =====");

                while (rs.next()) {

                    System.out.println(
                            rs.getString("Nombre") + " "
                                    + rs.getString("Apellido")
                    );

                    encontrado = true;
                }

                if (!encontrado) {
                    System.out.println("No hay personas con esa edad.");
                }
            }
        }
    }

    // OPCIÓN 3: Listar personas por orden alfabético
    public static void listarAlfabeticamente(Connection con) throws SQLException {

        String sql = "SELECT * FROM Persona ORDER BY Nombre ASC";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n===== PERSONAS ORDENADAS =====");

            while (rs.next()) {

                System.out.println(
                        rs.getString("Nombre") + " "
                                + rs.getString("Apellido") + " - "
                                + rs.getInt("Edad") + " años"
                );
            }
        }
    }

    // OPCIÓN 4: Insertar una nueva persona
    public static void insertarPersona(Connection con) throws SQLException {

        System.out.print("Introduce el ID: ");
        int id = Integer.parseInt(sc.nextLine());

        System.out.print("Introduce el nombre: ");
        String nombre = sc.nextLine();

        System.out.print("Introduce el apellido: ");
        String apellido = sc.nextLine();

        System.out.print("Introduce la edad: ");
        int edad = Integer.parseInt(sc.nextLine());

        System.out.print("Introduce el ID del país: ");
        int pais = Integer.parseInt(sc.nextLine());

        if (id <= 0 || edad < 0 || nombre.isBlank() || apellido.isBlank()) {
            System.out.println("Los datos introducidos no son válidos.");
            return;
        }

        String sql = "INSERT INTO Persona "
                + "(Id, Nombre, Apellido, Edad, Pais) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setString(2, nombre);
            ps.setString(3, apellido);
            ps.setInt(4, edad);
            ps.setInt(5, pais);

            ps.executeUpdate();

            System.out.println("Persona añadida correctamente.");
        }
    }
}
