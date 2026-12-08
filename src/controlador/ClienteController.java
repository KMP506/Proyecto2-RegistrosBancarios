/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;
import dao.ClienteDAO;
import modelo.Cliente;
import util.BancoException;
import util.ErrorSqlUtil;
import java.sql.SQLException;
import java.util.List;
/**
 *
 * @author matam
 */
public class ClienteController {

    private final ClienteDAO dao = new ClienteDAO();

    public List<Cliente> listar(String filtro)
            throws BancoException {

        try {
            return dao.listar(filtro);

        } catch (SQLException e) {
            throw new BancoException(ErrorSqlUtil.traducir(e));
        }
    }

    public void registrar(Cliente cliente)
            throws BancoException {

        validarCliente(cliente);

        try {

            if (dao.existeIdentificacion(
                    cliente.getIdentificacion(), null)) {

                throw new BancoException(
                        "Ya existe un cliente con esa identificación.");
            }

            dao.insertar(cliente);

        } catch (SQLException e) {
            throw new BancoException(ErrorSqlUtil.traducir(e));
        }
    }

    public void modificar(Cliente cliente)
            throws BancoException {

        validarCliente(cliente);

        if (cliente.getIdCliente() <= 0) {
            throw new BancoException("Seleccione un cliente.");
        }

        try {

            if (dao.existeIdentificacion(
                    cliente.getIdentificacion(),
                    cliente.getIdCliente())) {

                throw new BancoException(
                        "Ya existe un cliente con esa identificación.");
            }

            dao.actualizar(cliente);

        } catch (SQLException e) {
            throw new BancoException(ErrorSqlUtil.traducir(e));
        }
    }

    public void eliminar(int idCliente)
            throws BancoException {

        if (idCliente <= 0) {
            throw new BancoException("Seleccione un cliente.");
        }

        try {

            if (dao.contarCuentas(idCliente) > 0) {

                throw new BancoException(
                        "El cliente tiene cuentas asociadas y no puede eliminarse.");
            }

            dao.eliminar(idCliente);

        } catch (SQLException e) {
            throw new BancoException(ErrorSqlUtil.traducir(e));
        }
    }

    private void validarCliente(Cliente cliente)
            throws BancoException {

        validarCampo(cliente.getIdentificacion(), "Identificación", 20);
        validarCampo(cliente.getNombre(), "Nombre", 120);
        validarCampo(cliente.getTelefono(), "Teléfono", 20);
        validarCampo(cliente.getCorreo(), "Correo", 120);
    }

    private void validarCampo(String valor, String campo, int maximo)
            throws BancoException {

        if (valor == null || valor.isBlank()) {
            throw new BancoException(
                    "El campo " + campo + " es obligatorio.");
        }

        if (valor.length() > maximo) {
            throw new BancoException(
                    campo + " no puede superar " + maximo + " caracteres.");
        }
    }
}