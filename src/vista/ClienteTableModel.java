/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;
import modelo.Cliente;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
/**
 *
 * @author matam
 */
public class ClienteTableModel extends AbstractTableModel {

    private final String[] columnas = {
        "ID",
        "Identificación",
        "Nombre",
        "Teléfono",
        "Correo"
    };

    private List<Cliente> datos = new ArrayList<>();

    public void setDatos(List<Cliente> datos) {
        this.datos = new ArrayList<>(datos);
        fireTableDataChanged();
    }

    public Cliente getCliente(int fila) {
        return datos.get(fila);
    }

    @Override
    public int getRowCount() {
        return datos.size();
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
    public Class<?> getColumnClass(int columna) {

        if (columna == 0) {
            return Integer.class;
        }

        return String.class;
    }

    @Override
    public boolean isCellEditable(int fila, int columna) {
        return false;
    }

    @Override
    public Object getValueAt(int fila, int columna) {

        Cliente cliente = datos.get(fila);

        return switch (columna) {

            case 0 -> cliente.getIdCliente();
            case 1 -> cliente.getIdentificacion();
            case 2 -> cliente.getNombre();
            case 3 -> cliente.getTelefono();
            case 4 -> cliente.getCorreo();

            default -> null;
        };
    }
}