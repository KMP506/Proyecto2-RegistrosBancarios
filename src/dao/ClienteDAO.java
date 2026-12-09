/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;
import configuraciones.ConexionBD;
import modelo.Cliente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author matam
 */
public class ClienteDAO {

    public List<Cliente> listar(String filtro) throws SQLException {

        List<Cliente> clientes = new ArrayList<>();

        String sql = """
            SELECT id_cliente, identificacion, nombre, telefono, correo
            FROM clientes
            WHERE identificacion LIKE ? OR nombre LIKE ?
            ORDER BY id_cliente
            """;

        String busqueda = "%" + (filtro == null ? "" : filtro.trim()) + "%";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, busqueda);
            ps.setString(2, busqueda);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Cliente cliente = new Cliente();

                    cliente.setIdCliente(rs.getInt("id_cliente"));
                    cliente.setIdentificacion(rs.getString("identificacion"));
                    cliente.setNombre(rs.getString("nombre"));
                    cliente.setTelefono(rs.getString("telefono"));
                    cliente.setCorreo(rs.getString("correo"));

                    clientes.add(cliente);
                }
            }
        }

        return clientes;
    }

    public boolean existeIdentificacion(String identificacion,
            Integer excluirId) throws SQLException {

        String sql = "SELECT COUNT(*) FROM clientes WHERE identificacion = ?";

        if (excluirId != null) {
            sql += " AND id_cliente <> ?";
        }

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, identificacion);

            if (excluirId != null) {
                ps.setInt(2, excluirId);
            }

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void insertar(Cliente cliente) throws SQLException {

        String sql = """
            INSERT INTO clientes
            (identificacion, nombre, telefono, correo)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cliente.getIdentificacion());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());

            ps.executeUpdate();
        }
    }

    public void actualizar(Cliente cliente) throws SQLException {

        String sql = """
            UPDATE clientes
            SET identificacion = ?, nombre = ?,
                telefono = ?, correo = ?
            WHERE id_cliente = ?
            """;

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cliente.getIdentificacion());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());
            ps.setInt(5, cliente.getIdCliente());

            ps.executeUpdate();
        }
    }

    public int contarCuentas(int idCliente) throws SQLException {

        String sql = "SELECT COUNT(*) FROM cuentas WHERE id_cliente = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public void eliminar(int idCliente) throws SQLException {

        String sql = "DELETE FROM clientes WHERE id_cliente = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);
            ps.executeUpdate();
        }
    }
}