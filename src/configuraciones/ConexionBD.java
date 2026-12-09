/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package configuraciones;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
/**
 *
 * @author matam
 */
public class ConexionBD {
 
    private static final String URL =
            "jdbc:mariadb://localhost:3306/sistema_bancario?sslMode=disable";

    private static final String USER = "usuario_banco";
    private static final String PASS = "Banco2026";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static boolean probarConexion() {
        try (Connection con = getConnection()) {
            return con.isValid(2);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}