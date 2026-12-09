/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;
import dao.HistorialDAO;
import modelo.Movimiento;
import java.sql.SQLException;
import java.util.List;
/**
 *
 * @author matam
 */
public class HistorialController {

    private final HistorialDAO dao = new HistorialDAO();

    public List<String> listarCuentas()
            throws SQLException {

        return dao.listarCuentas();
    }

    public List<Movimiento> consultar(String numeroCuenta)
            throws SQLException {

        return dao.consultar(numeroCuenta);
    }
}