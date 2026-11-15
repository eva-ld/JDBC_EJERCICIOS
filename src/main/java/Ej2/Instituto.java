package Ej2;

import java.sql.*;

public class Instituto {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/Instituto";
        String usuario = "root";
        String contrasena = "root";

        try (Connection con = DriverManager.getConnection(url, usuario, contrasena)) {

            Statement st = con.createStatement();

            // Borrar la tabla si ya existe
            st.executeUpdate("DROP TABLE IF EXISTS notasfinales");

            // Crear la tabla notasfinales con las medias
            String crear = "CREATE TABLE notasfinales AS "
                    + "SELECT Mat, COD AS Cod, "
                    + "(NOTA1 + NOTA2 + NOTA3) / 3.0 AS NotaMedia "
                    + "FROM NOTAS";

            st.executeUpdate(crear);

            System.out.println("Tabla notasfinales creada correctamente.");

            // Consultar los datos de los alumnos
            String sql = "SELECT a.APEL_NOM AS NombreAlumno, "
                    + "a.POBLACION AS Localidad, "
                    + "s.NOMBRE AS Asignatura, "
                    + "n.NOTA1, n.NOTA2, nf.NotaMedia "
                    + "FROM ALUMNOS a "
                    + "INNER JOIN NOTAS n ON a.MAT = n.Mat "
                    + "INNER JOIN ASIGNATURAS s ON n.COD = s.COD "
                    + "INNER JOIN notasfinales nf "
                    + "ON n.Mat = nf.Mat AND n.COD = nf.Cod";

            ResultSet rs = st.executeQuery(sql);

            System.out.println("\n===== NOTAS DE LOS ALUMNOS =====");
            System.out.println("Alumno | Localidad | Asignatura | Nota 1 | Nota 2 | Nota media");

            while (rs.next()) {

                System.out.println(
                        rs.getString("NombreAlumno") + " | "
                                + rs.getString("Localidad") + " | "
                                + rs.getString("Asignatura") + " | "
                                + rs.getInt("NOTA1") + " | "
                                + rs.getInt("NOTA2") + " | "
                                + rs.getDouble("NotaMedia") + "\n"
                );
            }

            rs.close();
            st.close();

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
