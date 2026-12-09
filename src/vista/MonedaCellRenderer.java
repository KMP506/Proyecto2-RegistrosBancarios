/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

import util.FormatoMoneda;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
/**
 *
 * @author matam
 */
public class MonedaCellRenderer
        extends DefaultTableCellRenderer {

    public MonedaCellRenderer() {

        setHorizontalAlignment(SwingConstants.RIGHT);
    }

    @Override
    protected void setValue(Object valor) {

        if (valor instanceof Number numero) {

            setText(FormatoMoneda.formatear(numero));

        } else {

            setText("");
        }
    }
}