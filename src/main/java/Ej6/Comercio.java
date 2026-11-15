package Ej6;

import java.sql.*;
import java.util.Scanner;

public class Comercio {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/comercio";
        String usuario = "root";
        String contrasena = "root";

        try (Connection con = DriverManager.getConnection(url, usuario, contrasena)) {

            System.out.println("Conexión establecida correctamente.");

            int opcion;

            do {
                System.out.println("\n           MENÚ COMERCIO          ");
                System.out.println("1. Crear un pedido");
                System.out.println("2. Consultar pedidos de un cliente");
                System.out.println("3. Consultar detalles de un pedido");
                System.out.println("4. Consultar stock de un producto");
                System.out.println("5. Añadir productos a un pedido");
                System.out.println("6. Cambiar cantidad de un producto");
                System.out.println("7. Quitar un producto del pedido");
                System.out.println("8. Eliminar un pedido");
                System.out.println("0. Salir");

                opcion = pedirEntero("Elige una opción: ");

                try {
                    switch (opcion) {
                        case 1:
                            crearPedido(con);
                            break;
                        case 2:
                            pedidosCliente(con);
                            break;
                        case 3:
                            detallePedido(con);
                            break;
                        case 4:
                            consultarStock(con);
                            break;
                        case 5:
                            anadirProducto(con);
                            break;
                        case 6:
                            cambiarCantidad(con);
                            break;
                        case 7:
                            quitarProducto(con);
                            break;
                        case 8:
                            eliminarPedido(con);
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

    // Pedir números enteros
    public static int pedirEntero(String mensaje) {

        while (true) {
            System.out.print(mensaje);

            try {
                return Integer.parseInt(sc.nextLine().trim());

            } catch (NumberFormatException e) {
                System.out.println("Debes introducir un número entero.");
            }
        }
    }

    // Pedir números positivos
    public static int pedirPositivo(String mensaje) {

        int numero;

        do {
            numero = pedirEntero(mensaje);

            if (numero <= 0) {
                System.out.println("El número debe ser mayor que cero.");
            }

        } while (numero <= 0);

        return numero;
    }

    // Comprobar si existe el cliente
    public static boolean existeCliente(Connection con, int id) throws SQLException {

        String sql = "SELECT clienteID FROM clientes WHERE clienteID = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Comprobar si existe el pedido
    public static boolean existePedido(Connection con, int id) throws SQLException {

        String sql = "SELECT pedidoID FROM pedidos WHERE pedidoID = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Comprobar el pedido antes de modificarlo
    public static void comprobarPedido(Connection con, int id) throws SQLException {

        String sql = "SELECT pedidoID FROM pedidos WHERE pedidoID = ? FOR UPDATE";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new SQLException("El pedido no existe.");
                }
            }
        }
    }

    // Obtener la cantidad de un producto en un pedido
    public static int cantidadPedido(Connection con, int pedido, int producto)
            throws SQLException {

        String sql = "SELECT cantidad FROM detalle_pedidos "
                + "WHERE pedidoID = ? AND productoID = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, pedido);
            ps.setInt(2, producto);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("cantidad");
                }

                return 0;
            }
        }
    }

    // Descontar stock
    public static void descontarStock(Connection con, int producto, int cantidad)
            throws SQLException {

        String sql = "UPDATE productos SET stock = stock - ? "
                + "WHERE productoID = ? AND stock >= ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cantidad);
            ps.setInt(2, producto);
            ps.setInt(3, cantidad);

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "El producto no existe o no tiene suficiente stock.");
            }
        }
    }

    // Devolver stock
    public static void devolverStock(Connection con, int producto, int cantidad)
            throws SQLException {

        String sql = "UPDATE productos SET stock = stock + ? "
                + "WHERE productoID = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cantidad);
            ps.setInt(2, producto);

            if (ps.executeUpdate() != 1) {
                throw new SQLException("El producto no existe.");
            }
        }
    }

    // Insertar un producto en el detalle del pedido
    public static void insertarDetalle(Connection con, int pedido, int producto,
                                       int cantidad) throws SQLException {

        String sql = "INSERT INTO detalle_pedidos "
                + "(pedidoID, productoID, cantidad, precio_unidad) "
                + "SELECT ?, productoID, ?, precio "
                + "FROM productos WHERE productoID = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, pedido);
            ps.setInt(2, cantidad);
            ps.setInt(3, producto);

            if (ps.executeUpdate() != 1) {
                throw new SQLException("El producto no existe.");
            }
        }
    }

    // 1. CREAR UN PEDIDO
    public static void crearPedido(Connection con) throws SQLException {

        int cliente = pedirPositivo("ID del cliente: ");

        if (!existeCliente(con, cliente)) {
            System.out.println("El cliente no existe.");
            return;
        }

        int numero = pedirPositivo("¿Cuántos productos distintos quieres añadir?: ");

        int[] productos = new int[numero];
        int[] cantidades = new int[numero];

        for (int i = 0; i < numero; i++) {

            productos[i] = pedirPositivo("ID del producto " + (i + 1) + ": ");
            cantidades[i] = pedirPositivo("Cantidad: ");

            for (int j = 0; j < i; j++) {

                if (productos[i] == productos[j]) {
                    System.out.println("Has repetido un producto. Pedido cancelado.");
                    return;
                }
            }
        }

        int pedido = -1;

        try {
            con.setAutoCommit(false);

            String sql = "INSERT INTO pedidos (clienteID, fecha) "
                    + "VALUES (?, CURRENT_DATE())";

            try (PreparedStatement ps = con.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, cliente);
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {
                        pedido = rs.getInt(1);
                    } else {
                        throw new SQLException("No se ha generado el ID del pedido.");
                    }
                }
            }

            for (int i = 0; i < numero; i++) {

                descontarStock(con, productos[i], cantidades[i]);

                insertarDetalle(con, pedido, productos[i], cantidades[i]);
            }

            con.commit();

            System.out.println("Pedido " + pedido + " creado correctamente.");

        } catch (SQLException e) {

            con.rollback();

            System.out.println("Pedido cancelado. No se ha guardado nada: "
                    + e.getMessage());

            return;

        } finally {
            con.setAutoCommit(true);
        }

        mostrarDetalle(con, pedido);
    }

    // 2. CONSULTAR PEDIDOS DE UN CLIENTE
    public static void pedidosCliente(Connection con) throws SQLException {

        int cliente = pedirPositivo("ID del cliente: ");

        if (!existeCliente(con, cliente)) {
            System.out.println("El cliente no existe.");
            return;
        }

        String sql = "SELECT p.pedidoID, p.fecha, "
                + "COALESCE(SUM(d.cantidad * d.precio_unidad), 0) AS total "
                + "FROM pedidos p "
                + "LEFT JOIN detalle_pedidos d ON p.pedidoID = d.pedidoID "
                + "WHERE p.clienteID = ? "
                + "GROUP BY p.pedidoID, p.fecha "
                + "ORDER BY p.pedidoID";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cliente);

            try (ResultSet rs = ps.executeQuery()) {

                boolean encontrado = false;

                while (rs.next()) {

                    System.out.println(
                            "Pedido: " + rs.getInt("pedidoID")
                                    + " | Fecha: " + rs.getDate("fecha")
                                    + " | Total: " + rs.getBigDecimal("total") + " €"
                    );

                    encontrado = true;
                }

                if (!encontrado) {
                    System.out.println("Este cliente no tiene pedidos.");
                }
            }
        }
    }

    // 3. CONSULTAR DETALLES DE UN PEDIDO
    public static void detallePedido(Connection con) throws SQLException {

        int pedido = pedirPositivo("ID del pedido: ");

        mostrarDetalle(con, pedido);
    }

    // Mostrar productos, cantidades, precios y total
    public static void mostrarDetalle(Connection con, int pedido)
            throws SQLException {

        if (!existePedido(con, pedido)) {
            System.out.println("El pedido no existe.");
            return;
        }

        String sql = "SELECT p.nombre, d.cantidad, d.precio_unidad, "
                + "d.cantidad * d.precio_unidad AS subtotal "
                + "FROM detalle_pedidos d "
                + "INNER JOIN productos p "
                + "ON d.productoID = p.productoID "
                + "WHERE d.pedidoID = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, pedido);

            try (ResultSet rs = ps.executeQuery()) {

                java.math.BigDecimal total = java.math.BigDecimal.ZERO;

                System.out.println("\n===== DETALLE DEL PEDIDO " + pedido + " =====");

                while (rs.next()) {

                    System.out.println(
                            rs.getString("nombre")
                                    + " | " + rs.getInt("cantidad") + " unidades x "
                                    + rs.getBigDecimal("precio_unidad") + " € = "
                                    + rs.getBigDecimal("subtotal") + " €"
                    );

                    total = total.add(rs.getBigDecimal("subtotal"));
                }

                System.out.println("TOTAL: " + total + " €");
            }
        }
    }

    // 4. CONSULTAR STOCK DE UN PRODUCTO
    public static void consultarStock(Connection con) throws SQLException {

        int producto = pedirPositivo("ID del producto: ");

        String sql = "SELECT nombre, stock FROM productos "
                + "WHERE productoID = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, producto);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    System.out.println(
                            rs.getString("nombre")
                                    + " | Stock: " + rs.getInt("stock")
                    );

                } else {
                    System.out.println("El producto no existe.");
                }
            }
        }
    }

    // 5. AÑADIR PRODUCTOS A UN PEDIDO
    public static void anadirProducto(Connection con) throws SQLException {

        int pedido = pedirPositivo("ID del pedido: ");
        int producto = pedirPositivo("ID del producto: ");
        int cantidad = pedirPositivo("Unidades que quieres añadir: ");

        try {
            con.setAutoCommit(false);

            comprobarPedido(con, pedido);

            int anterior = cantidadPedido(con, pedido, producto);

            descontarStock(con, producto, cantidad);

            if (anterior == 0) {

                insertarDetalle(con, pedido, producto, cantidad);

            } else {

                String sql = "UPDATE detalle_pedidos "
                        + "SET cantidad = cantidad + ? "
                        + "WHERE pedidoID = ? AND productoID = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, cantidad);
                    ps.setInt(2, pedido);
                    ps.setInt(3, producto);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("No se pudo actualizar el pedido.");
                    }
                }
            }

            con.commit();

            System.out.println("Producto añadido correctamente.");

        } catch (SQLException e) {

            con.rollback();
            System.out.println("Sin cambios: " + e.getMessage());

        } finally {
            con.setAutoCommit(true);
        }
    }

    // 6. CAMBIAR CANTIDAD DE UN PRODUCTO
    public static void cambiarCantidad(Connection con) throws SQLException {

        int pedido = pedirPositivo("ID del pedido: ");
        int producto = pedirPositivo("ID del producto: ");
        int nueva = pedirPositivo("Nueva cantidad: ");

        try {
            con.setAutoCommit(false);

            comprobarPedido(con, pedido);

            int anterior = cantidadPedido(con, pedido, producto);

            if (anterior == 0) {
                throw new SQLException("Ese producto no está en el pedido.");
            }

            if (nueva > anterior) {
                descontarStock(con, producto, nueva - anterior);
            }

            if (nueva < anterior) {
                devolverStock(con, producto, anterior - nueva);
            }

            String sql = "UPDATE detalle_pedidos SET cantidad = ? "
                    + "WHERE pedidoID = ? AND productoID = ?";

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, nueva);
                ps.setInt(2, pedido);
                ps.setInt(3, producto);

                if (ps.executeUpdate() != 1) {
                    throw new SQLException("No se pudo cambiar la cantidad.");
                }
            }

            con.commit();

            System.out.println("Cantidad modificada correctamente.");

        } catch (SQLException e) {

            con.rollback();
            System.out.println("Sin cambios: " + e.getMessage());

        } finally {
            con.setAutoCommit(true);
        }
    }

    // 7. QUITAR UN PRODUCTO DEL PEDIDO
    public static void quitarProducto(Connection con) throws SQLException {

        int pedido = pedirPositivo("ID del pedido: ");
        int producto = pedirPositivo("ID del producto que quieres quitar: ");

        try {
            con.setAutoCommit(false);

            comprobarPedido(con, pedido);

            int cantidad = cantidadPedido(con, pedido, producto);

            if (cantidad == 0) {
                throw new SQLException("Ese producto no está en el pedido.");
            }

            String sql = "DELETE FROM detalle_pedidos "
                    + "WHERE pedidoID = ? AND productoID = ?";

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, pedido);
                ps.setInt(2, producto);

                if (ps.executeUpdate() != 1) {
                    throw new SQLException("No se pudo quitar el producto.");
                }
            }

            devolverStock(con, producto, cantidad);

            con.commit();

            System.out.println("Producto eliminado y stock restaurado.");

        } catch (SQLException e) {

            con.rollback();
            System.out.println("Sin cambios: " + e.getMessage());

        } finally {
            con.setAutoCommit(true);
        }
    }

    // 8. ELIMINAR UN PEDIDO COMPLETO
    public static void eliminarPedido(Connection con) throws SQLException {

        int pedido = pedirPositivo("ID del pedido que quieres eliminar: ");

        try {
            con.setAutoCommit(false);

            comprobarPedido(con, pedido);

            // Obtener los productos y cantidades del pedido
            String consultar = "SELECT productoID, cantidad "
                    + "FROM detalle_pedidos WHERE pedidoID = ?";

            try (PreparedStatement ps = con.prepareStatement(consultar)) {

                ps.setInt(1, pedido);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        devolverStock(
                                con,
                                rs.getInt("productoID"),
                                rs.getInt("cantidad")
                        );
                    }
                }
            }

            // Eliminar los artículos del pedido
            String borrarDetalles = "DELETE FROM detalle_pedidos "
                    + "WHERE pedidoID = ?";

            try (PreparedStatement ps = con.prepareStatement(borrarDetalles)) {

                ps.setInt(1, pedido);
                ps.executeUpdate();
            }

            // Eliminar el pedido
            String borrarPedido = "DELETE FROM pedidos WHERE pedidoID = ?";

            try (PreparedStatement ps = con.prepareStatement(borrarPedido)) {

                ps.setInt(1, pedido);

                if (ps.executeUpdate() != 1) {
                    throw new SQLException("No se pudo eliminar el pedido.");
                }
            }

            con.commit();

            System.out.println("Pedido eliminado y stock restaurado.");

        } catch (SQLException e) {

            con.rollback();
            System.out.println("Sin cambios: " + e.getMessage());

        } finally {
            con.setAutoCommit(true);
        }
    }
}
