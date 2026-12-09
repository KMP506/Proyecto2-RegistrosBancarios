/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;
import modelo.Cuenta;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import javax.swing.table.AbstractTableModel;
/**
 *
 * @author matam
 */
public class CuentaTableModel extends AbstractTableModel {

    private List<Cuenta> cuentas = new ArrayList<>();

    private final String[] columnas = {
        "ID",
        "Número de cuenta",
        "Propietario",
        "Saldo",
        "Fecha de apertura",
        "Estado"
    };

    public void setCuentas(List<Cuenta> cuentas) {

        this.cuentas = new ArrayList<>(cuentas);
        fireTableDataChanged();
    }

    public Cuenta getCuenta(int fila) {

        return cuentas.get(fila);
    }

    @Override
    public int getRowCount() {

        return cuentas.size();
    }

    @Override
    public int getColumnCount() {

        return columnas.length;
    }

    @Override
    public String getColumnName(int columna) {

        return columnas[columna];
    }

    @Override
    public boolean isCellEditable(int fila, int columna) {

        return false;
    }

    @Override
    public Class<?> getColumnClass(int columna) {

        return switch (columna) {
            case 0 -> Integer.class;
            case 3 -> BigDecimal.class;
            case 4 -> LocalDateTime.class;
            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int fila, int columna) {

        Cuenta cuenta = cuentas.get(fila);

        return switch (columna) {

            case 0 -> cuenta.getIdCuenta();
            case 1 -> cuenta.getNumeroCuenta();
            case 2 -> cuenta.getNombreCliente();
            case 3 -> cuenta.getSaldo();
            case 4 -> cuenta.getFechaApertura();
            case 5 -> cuenta.getEstado();

            default -> null;
        };
    }
}