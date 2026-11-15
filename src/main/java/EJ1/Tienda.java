package EJ1;

import java.sql.*;
import java.util.Scanner;

public class Tienda {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

      try (Connection con = ConexionBD.getConexion()) {

            System.out.println("Conexión establecida correctamente.");

            // APARTADO 1
            crearArtFab(con);
            mostrarArtFab(con);

            // APARTADO 2
            int opcion;

            do {
                System.out.println("\n      MENÚ TIENDA         ");
                System.out.println("1. Listar artículos por precio");
                System.out.println("2. Añadir fabricante");
                System.out.println("3. Modificar precio del disco duro");
                System.out.println("4. Eliminar artículo");
                System.out.println("5. Salir");
                System.out.print("Elige una opción: ");

                opcion = Integer.parseInt(sc.nextLine());

                switch (opcion) {
                    case 1:
                        listarArticulos(con);
                        break;
                    case 2:
                        anadirFabricante(con);
                        break;
                    case 3:
                        modificarPrecio(con);
                        break;
                    case 4:
                        eliminarArticulo(con);
                        break;
                    case 5:
                        System.out.println("Fin del programa.");
                        break;
                    default:
                        System.out.println("Opción incorrecta.");
                }

            } while (opcion != 5);

        } catch (SQLException e) {
            System.out.println("Error SQL: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Debes introducir un número válido.");
        }
    }

    // APARTADO 1: CREAR TABLA ARTFAB
    public static void crearArtFab(Connection con) throws SQLException {

        String sql = "CREATE TABLE IF NOT EXISTS ArtFab AS "
                + "SELECT a.Nombre AS Articulo, "
                + "f.Nombre AS Fabricante, "
                + "a.Precio, "
                + "CASE "
                + "WHEN a.Precio < 200 THEN a.Precio * 0.10 "
                + "WHEN a.Precio < 500 THEN a.Precio * 0.08 "
                + "WHEN a.Precio < 700 THEN a.Precio * 0.06 "
                + "ELSE a.Precio "
                + "END AS iva "
                + "FROM Articulos a "
                + "INNER JOIN Fabricantes f "
                + "ON a.CLFAB = f.CLFAB";

        try (Statement stmt = con.createStatement()) {
            stmt.executeUpdate(sql);
            System.out.println("Tabla ArtFab creada.");
        }
    }

    // MOSTRAR ARTFAB
    public static void mostrarArtFab(Connection con) throws SQLException {

        String sql = "SELECT * FROM ArtFab";

        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n===== TABLA ARTFAB =====");

            while (rs.next()) {
                System.out.println(
                        rs.getString("Articulo") + " | "
                                + rs.getString("Fabricante") + " | "
                                + rs.getDouble("Precio") + " € | IVA: "
                                + rs.getDouble("iva") + " €"
                );
            }
        }
    }

    // OPCIÓN 1: LISTAR ARTÍCULOS POR PRECIO
    public static void listarArticulos(Connection con) throws SQLException {

        System.out.print("Introduce el precio máximo: ");
        double precio = Double.parseDouble(sc.nextLine());

        String sql = "SELECT * FROM Articulos WHERE Precio < ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDouble(1, precio);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println(
                            rs.getString("Nombre") + " - " + rs.getInt("Precio") + " €"
                    );
                }
            }
        }
    }

    // OPCIÓN 2: AÑADIR FABRICANTE
    public static void anadirFabricante(Connection con) throws SQLException {

        System.out.print("Introduce el código del fabricante: ");
        int codigo = Integer.parseInt(sc.nextLine());

        System.out.print("Introduce el nombre del fabricante: ");
        String nombre = sc.nextLine();

        String sql = "INSERT INTO Fabricantes (CLFAB, Nombre) VALUES (?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, codigo);
            ps.setString(2, nombre);

            ps.executeUpdate();
            System.out.println("Fabricante añadido correctamente.");
        }
    }

    // OPCIÓN 3: MODIFICAR PRECIO
    public static void modificarPrecio(Connection con) throws SQLException {

        System.out.print("Introduce el porcentaje de descuento: ");
        double porcentaje = Double.parseDouble(sc.nextLine());

        String sql = "UPDATE Articulos "
                + "SET Precio = Precio - (Precio * ? / 100) "
                + "WHERE Nombre = 'Disco Duro 300Gb'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDouble(1, porcentaje);

            int filas = ps.executeUpdate();
            System.out.println("Artículos modificados: " + filas);
        }
    }

    // OPCIÓN 4: ELIMINAR ARTÍCULO
    public static void eliminarArticulo(Connection con) throws SQLException {

        System.out.print("Introduce el nombre del artículo: ");
        String nombre = sc.nextLine();

        String sql = "DELETE FROM Articulos WHERE Nombre = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nombre);

            int filas = ps.executeUpdate();
            System.out.println("Artículos eliminados: " + filas);
        }
    }
}
