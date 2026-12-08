/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;
import configuraciones.ConexionBD;
import modelo.Cuenta;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author matam
 */
public class CuentaDAO {

    public int crear(int idCliente) throws SQLException {

        String sql = "{CALL sp_crear_cuenta(?, ?)}";

        try (Connection con = ConexionBD.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idCliente);
            cs.registerOutParameter(2, Types.INTEGER);

            cs.execute();

            return cs.getInt(2);
        }
    }

    public List<Cuenta> listar(Integer idCliente) throws SQLException {

        List<Cuenta> cuentas = new ArrayList<>();

        String sql = """
            SELECT c.id_cuenta,
                   c.id_cliente,
                   c.numero_cuenta,
                   c.saldo,
                   c.fecha_apertura,
                   c.estado,
                   cl.nombre,
                   cl.identificacion
            FROM cuentas c
            INNER JOIN clientes cl
                ON c.id_cliente = cl.id_cliente
            """;

        if (idCliente != null) {
            sql += " WHERE c.id_cliente = ?";
        }

        sql += " ORDER BY c.id_cuenta";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (idCliente != null) {
                ps.setInt(1, idCliente);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Cuenta cuenta = new Cuenta();

                    cuenta.setIdCuenta(rs.getInt("id_cuenta"));
                    cuenta.setIdCliente(rs.getInt("id_cliente"));
                    cuenta.setNumeroCuenta(rs.getString("numero_cuenta"));
                    cuenta.setSaldo(rs.getBigDecimal("saldo"));

                    cuenta.setFechaApertura(
                            rs.getTimestamp("fecha_apertura")
                              .toLocalDateTime()
                    );

                    cuenta.setEstado(rs.getString("estado"));
                    cuenta.setNombreCliente(rs.getString("nombre"));
                    cuenta.setIdentificacionCliente(
                            rs.getString("identificacion")
                    );

                    cuentas.add(cuenta);
                }
            }
        }

        return cuentas;
    }

    public boolean cerrar(int idCuenta) throws SQLException {

        String sql = """
            UPDATE cuentas
            SET estado = 'CERRADA'
            WHERE id_cuenta = ?
            AND estado = 'ACTIVA'
            AND saldo = 0
            """;

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCuenta);

            return ps.executeUpdate() == 1;
        }
    }
}