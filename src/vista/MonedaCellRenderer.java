/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
/**
 *
 * @author matam
 */
public class MonedaCellRenderer extends DefaultTableCellRenderer {

    private final NumberFormat formato = NumberFormat.getCurrencyInstance( Locale.forLanguageTag("es-CR") );

    public MonedaCellRenderer() {
        setHorizontalAlignment(SwingConstants.RIGHT);
    }

    @Override
    protected void setValue(Object valor) {

        if (valor instanceof Number numero) {
            setText(formato.format(numero));
        } else {
            setText("");
        }
    }
}