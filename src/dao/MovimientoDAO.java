/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import modelo.Movimiento;
/**
 *
 * @author matam
 */
public class MovimientoDAO {

    public void registrarMovimiento(
            Connection con, Movimiento movimiento)
            throws SQLException {

        String sql =
                "{CALL sp_registrar_movimiento(?, ?, ?, ?, ?, ?)}";

        try (CallableStatement cs = con.prepareCall(sql)) {

            if (movimiento.getIdCuentaOrigen() == null) {

                cs.setNull(1, Types.INTEGER);

            } else {

                cs.setInt(1, movimiento.getIdCuentaOrigen());
            }

            if (movimiento.getIdCuentaDestino() == null) {

                cs.setNull(2, Types.INTEGER);

            } else {

                cs.setInt(2, movimiento.getIdCuentaDestino());
            }

            cs.setString(3, movimiento.getTipo());

            cs.setBigDecimal(4, movimiento.getMonto());

            cs.setString(5, movimiento.getEstado());

            cs.setString(6, movimiento.getDetalle());

            cs.execute();
        }
    }
}
