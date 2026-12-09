/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Currency;

/**
 *
 * @author matam
 */
public final class FormatoMoneda {

    private FormatoMoneda() {
    }

    public static String formatear(Number monto) {

        if (monto == null) {
            return "";
        }

        NumberFormat formato = NumberFormat.getCurrencyInstance( Locale.forLanguageTag("es-CR"));

        formato.setCurrency(Currency.getInstance("CRC"));
        formato.setMinimumFractionDigits(2);
        formato.setMaximumFractionDigits(2);

        return formato.format(monto);
    }
}