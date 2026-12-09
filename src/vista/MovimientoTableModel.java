/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;
import modelo.Movimiento;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import javax.swing.table.AbstractTableModel;
/**
 *
 * @author matam
 */
public class MovimientoTableModel extends AbstractTableModel {

    private List<Movimiento> movimientos = new ArrayList<>();

    private final String[] columnas = {
        "ID",
        "Fecha",
        "Tipo",
        "Cuenta origen",
        "Cuenta destino",
        "Monto",
        "Estado",
        "Detalle"
    };

    public void setMovimientos(List<Movimiento> movimientos) {

        this.movimientos = new ArrayList<>(movimientos);

        fireTableDataChanged();
    }

    public Movimiento getMovimiento(int fila) {

        return movimientos.get(fila);
    }

    @Override
    public int getRowCount() {

        return movimientos.size();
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
            case 1 -> LocalDateTime.class;
            case 5 -> BigDecimal.class;

            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int fila, int columna) {

        Movimiento movimiento = movimientos.get(fila);

        return switch (columna) {

            case 0 -> movimiento.getIdMovimiento();
            case 1 -> movimiento.getFecha();
            case 2 -> movimiento.getTipo();
            case 3 -> movimiento.getCuentaOrigen();
            case 4 -> movimiento.getCuentaDestino();
            case 5 -> movimiento.getMonto();
            case 6 -> movimiento.getEstado();
            case 7 -> movimiento.getDetalle();

            default -> null;
        };
    }
}