/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;
import java.math.BigDecimal;
import java.sql.SQLException;
import modelo.ResultadoOperacion;
import modelo.enums.TipoOperacion;
import modelo.servicio.OperacionBancariaServicio;
/**
 *
 * @author kevin
 */
public class CtrlOperaciones {
    private final OperacionBancariaServicio servicio;

    public CtrlOperaciones() {
        this.servicio = new OperacionBancariaServicio();
    }

    public ResultadoOperacion ejecutarOperacion(
            TipoOperacion tipo,
            Integer cuentaOrigen,
            Integer cuentaDestino,
            String montoTexto,
            boolean simularError) throws SQLException {
        if (montoTexto == null || montoTexto.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Ingrese el monto de la operacion.");
        }
        BigDecimal monto;
        try {
            monto = new BigDecimal(montoTexto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Ingrese un monto numerico valido.");
        }

        return servicio.ejecutar(
                tipo,
                cuentaOrigen,
                cuentaDestino,
                monto,
                simularError
        );
    } 
}
