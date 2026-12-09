/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;
import dao.CuentaDAO;
import dao.ClienteDAO;
import modelo.Cuenta;
import modelo.Cliente;
import java.sql.SQLException;
import java.util.List;
/**
 *
 * @author matam
 */
public class CuentaController {

    private final CuentaDAO cuentaDAO = new CuentaDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();

    public List<Cliente> listarClientes() throws SQLException {

        return clienteDAO.listar("");
    }

    public List<Cuenta> listar(Integer idCliente) throws SQLException {

        return cuentaDAO.listar(idCliente);
    }

    public int crear(int idCliente) throws SQLException {

        if (idCliente <= 0) {
            throw new IllegalArgumentException( "Debe seleccionar un cliente válido." );
        }

        return cuentaDAO.crear(idCliente);
    }

    public void cerrar(int idCuenta) throws SQLException {

        if (idCuenta <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una cuenta válida.");
        }

        if (!cuentaDAO.cerrar(idCuenta)) {

            throw new IllegalStateException("No se pudo cerrar la cuenta. "+ "Debe estar activa y tener saldo cero.");
        }
    }
}