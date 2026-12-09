/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;
import java.math.BigDecimal;
/**
 *
 * @author matam
 */
public final class Validador {

    private static final BigDecimal MONTO_MAXIMO =
            new BigDecimal("9999999999999.99");

    private Validador() {
    }

    public static void validarCampo(
            String valor, String campo, int maximo)
            throws BancoException {

        if (valor == null || valor.isBlank()) {

            throw new BancoException(
                    "El campo " + campo + " es obligatorio.");
        }

        if (valor.length() > maximo) {

            throw new BancoException(
                    campo + " no puede superar "
                    + maximo + " caracteres.");
        }
    }

    public static void validarCorreo(String correo)
            throws BancoException {

        if (correo == null ||
                !correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new BancoException(
                    "Ingrese un correo electrónico válido.");
        }
    }

    public static void validarMonto(BigDecimal monto)
            throws BancoException {

        if (monto == null || monto.signum() <= 0) {

            throw new BancoException(
                    "El monto debe ser mayor que cero.");
        }

        if (monto.stripTrailingZeros().scale() > 2) {

            throw new BancoException(
                    "El monto no puede tener más de dos decimales.");
        }

        if (monto.compareTo(MONTO_MAXIMO) > 0) {

            throw new BancoException(
                    "El monto supera el límite permitido.");
        }
    }
}