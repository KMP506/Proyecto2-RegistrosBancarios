/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.servicio;
import configuraciones.ConexionBD;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import modelo.ResultadoOperacion;
import modelo.enums.TipoOperacion;
import modelo.enums.EstadoMovimiento;
/**
 *
 * @author kevin
 */
public class OperacionBancariaServicio {
   private static final BigDecimal MONTO_MAXIMO =
            new BigDecimal("9999999999999.99");

    public ResultadoOperacion ejecutar(
            TipoOperacion tipo,
            Integer origen,
            Integer destino,
            BigDecimal monto,
            boolean simularError) throws SQLException {

        validarDatos(tipo, origen, destino, monto);

        if (simularError && tipo != TipoOperacion.TRANSFERENCIA) {
            throw new IllegalArgumentException(
                    "La simulacion solo aplica a transferencias.");
        }

        try (Connection con = ConexionBD.getConnection()) {

            con.setAutoCommit(false);

            try {

                DatosCuenta cuentaOrigen = null;
                DatosCuenta cuentaDestino = null;

                switch (tipo) {

                    case DEPOSITO:
                        cuentaDestino = bloquearCuenta(con, destino);
                        break;

                    case RETIRO:
                        cuentaOrigen = bloquearCuenta(con, origen);
                        break;

                    case TRANSFERENCIA:

                        if (origen < destino) {

                            cuentaOrigen =
                                    bloquearCuenta(con, origen);

                            cuentaDestino =
                                    bloquearCuenta(con, destino);

                        } else {

                            cuentaDestino =
                                    bloquearCuenta(con, destino);

                            cuentaOrigen =
                                    bloquearCuenta(con, origen);
                        }

                        break;
                }

                if (cuentaOrigen != null
                        && !cuentaOrigen.estado.equals("ACTIVA")) {

                    return rechazar(con, tipo, origen,
                            destino, monto,
                            "La cuenta de origen esta cerrada.");
                }

                if (cuentaDestino != null
                        && !cuentaDestino.estado.equals("ACTIVA")) {

                    return rechazar(con, tipo, origen,
                            destino, monto,
                            "La cuenta de destino esta cerrada.");
                }

                if (cuentaOrigen != null
                        && cuentaOrigen.saldo.compareTo(monto) < 0) {

                    return rechazar(con, tipo, origen,
                            destino, monto,
                            "Fondos insuficientes.");
                }

                if (cuentaDestino != null
                        && cuentaDestino.saldo.add(monto)
                                .compareTo(MONTO_MAXIMO) > 0) {

                    return rechazar(con, tipo, origen,
                            destino, monto,
                            "El saldo supera el maximo permitido.");
                }

                switch (tipo) {

                    case DEPOSITO:

                        actualizarSaldo(con, destino,
                                cuentaDestino.saldo.add(monto));

                        break;

                    case RETIRO:

                        actualizarSaldo(con, origen,
                                cuentaOrigen.saldo.subtract(monto));

                        break;

                    case TRANSFERENCIA:

                        actualizarSaldo(con, origen,
                                cuentaOrigen.saldo.subtract(monto));

                        if (simularError) {

                            throw new SQLException(
                                    "Error simulado en la transferencia");
                        }

                        actualizarSaldo(con, destino,
                                cuentaDestino.saldo.add(monto));

                        break;
                }

                String detalle =
                        "Operacion realizada correctamente.";

                registrarMovimiento(con, tipo, origen,
                        destino, monto,
                        EstadoMovimiento.APLICADO, detalle);

                con.commit();

                return new ResultadoOperacion(
                        EstadoMovimiento.APLICADO, detalle);

            } catch (SQLException | RuntimeException e) {

                try {
                    con.rollback();
                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }

                throw e;
            }
        }
    }

    public void validarDatos(
            TipoOperacion tipo,
            Integer origen,
            Integer destino,
            BigDecimal monto) {

        if (tipo == null) {
            throw new IllegalArgumentException(
                    "Seleccione el tipo de operacion.");
        }

        if (monto == null
                || monto.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "El monto debe ser mayor que cero.");
        }

        if (monto.scale() > 2) {
            throw new IllegalArgumentException(
                    "El monto debe tener maximo dos decimales.");
        }

        if (monto.compareTo(MONTO_MAXIMO) > 0) {
            throw new IllegalArgumentException(
                    "El monto supera el maximo permitido.");
        }

        switch (tipo) {

            case DEPOSITO:

                if (destino == null || destino <= 0
                        || origen != null) {

                    throw new IllegalArgumentException(
                            "Seleccione una cuenta de destino valida.");
                }

                break;

            case RETIRO:

                if (origen == null || origen <= 0
                        || destino != null) {

                    throw new IllegalArgumentException(
                            "Seleccione una cuenta de origen valida.");
                }

                break;

            case TRANSFERENCIA:

                if (origen == null || destino == null
                        || origen <= 0 || destino <= 0) {

                    throw new IllegalArgumentException(
                            "Seleccione ambas cuentas.");
                }

                if (origen.equals(destino)) {

                    throw new IllegalArgumentException(
                            "Las cuentas deben ser diferentes.");
                }

                break;
        }
    }

    private DatosCuenta bloquearCuenta(
            Connection con, int idCuenta) throws SQLException {

        String sql = "SELECT saldo, estado FROM cuentas "
                + "WHERE id_cuenta = ? FOR UPDATE";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCuenta);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new DatosCuenta(
                            rs.getBigDecimal("saldo"),
                            rs.getString("estado"));
                }

                throw new IllegalArgumentException(
                        "La cuenta seleccionada no existe.");
            }
        }
    }

    private void actualizarSaldo(
            Connection con,
            int idCuenta,
            BigDecimal saldo) throws SQLException {

        String sql = "UPDATE cuentas SET saldo = ? "
                + "WHERE id_cuenta = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBigDecimal(1, saldo);
            ps.setInt(2, idCuenta);

            if (ps.executeUpdate() != 1) {

                throw new SQLException(
                        "No se pudo actualizar el saldo.");
            }
        }
    }

    private void registrarMovimiento(
            Connection con,
            TipoOperacion tipo,
            Integer origen,
            Integer destino,
            BigDecimal monto,
            EstadoMovimiento estado,
            String detalle) throws SQLException {

        String sql = "{CALL sp_registrar_movimiento(?,?,?,?,?,?)}";

        try (CallableStatement cs = con.prepareCall(sql)) {

            if (origen == null) {
                cs.setNull(1, Types.INTEGER);
            } else {
                cs.setInt(1, origen);
            }

            if (destino == null) {
                cs.setNull(2, Types.INTEGER);
            } else {
                cs.setInt(2, destino);
            }

            cs.setString(3, tipo.name());
            cs.setBigDecimal(4, monto);
            cs.setString(5, estado.name());
            cs.setString(6, detalle);

            cs.execute();
        }
    }

    private ResultadoOperacion rechazar(
            Connection con,
            TipoOperacion tipo,
            Integer origen,
            Integer destino,
            BigDecimal monto,
            String detalle) throws SQLException {

        registrarMovimiento(con, tipo, origen,
                destino, monto,
                EstadoMovimiento.RECHAZADO, detalle);

        con.commit();

        return new ResultadoOperacion(
                EstadoMovimiento.RECHAZADO, detalle);
    }

    private static class DatosCuenta {

        private BigDecimal saldo;
        private String estado;

        public DatosCuenta(BigDecimal saldo, String estado) {

            this.saldo = saldo;
            this.estado = estado;
        }
    }
}
