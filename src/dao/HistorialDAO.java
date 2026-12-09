/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import configuraciones.ConexionBD;
import modelo.Movimiento;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author matam
 */
public class HistorialDAO {

    public List<String> listarCuentas() throws SQLException {

        List<String> cuentas = new ArrayList<>();

        String sql = """
            SELECT numero_cuenta
            FROM cuentas
            ORDER BY id_cuenta
            """;

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                cuentas.add(rs.getString("numero_cuenta"));
            }
        }

        return cuentas;
    }

    public List<Movimiento> consultar(String numeroCuenta)
            throws SQLException {

        List<Movimiento> movimientos = new ArrayList<>();

        String sql = """
            SELECT m.id_movimiento,
                   m.fecha,
                   m.tipo,
                   co.numero_cuenta AS numero_origen,
                   cd.numero_cuenta AS numero_destino,
                   m.monto,
                   m.estado,
                   m.detalle
            FROM movimientos m
            LEFT JOIN cuentas co
                ON m.cuenta_origen = co.id_cuenta
            LEFT JOIN cuentas cd
                ON m.cuenta_destino = cd.id_cuenta
            """;

        if (numeroCuenta != null && !numeroCuenta.isBlank()) {

            sql += """
                 WHERE co.numero_cuenta = ?
                    OR cd.numero_cuenta = ?
                """;
        }

        sql += " ORDER BY m.fecha DESC, m.id_movimiento DESC";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (numeroCuenta != null && !numeroCuenta.isBlank()) {

                ps.setString(1, numeroCuenta);
                ps.setString(2, numeroCuenta);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Movimiento movimiento = new Movimiento();

                    movimiento.setIdMovimiento(
                            rs.getInt("id_movimiento"));

                    movimiento.setFecha(
                            rs.getTimestamp("fecha").toLocalDateTime());

                    movimiento.setTipo(rs.getString("tipo"));

                    movimiento.setCuentaOrigen(
                            rs.getString("numero_origen"));

                    movimiento.setCuentaDestino(
                            rs.getString("numero_destino"));

                    movimiento.setMonto(rs.getBigDecimal("monto"));

                    movimiento.setEstado(rs.getString("estado"));

                    movimiento.setDetalle(rs.getString("detalle"));

                    movimientos.add(movimiento);
                }
            }
        }

        return movimientos;
    }
}