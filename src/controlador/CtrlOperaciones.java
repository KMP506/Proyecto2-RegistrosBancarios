/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;
import dao.CuentaDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import modelo.Cuenta;
import modelo.ResultadoOperacion;
import modelo.enums.TipoOperacion;
import modelo.enums.EstadoMovimiento;
import modelo.servicio.OperacionBancariaServicio;
import vista.PnlOperaciones;
/**
 *
 * @author kevin
 */
public class CtrlOperaciones {
   private OperacionBancariaServicio servicio;
    private CuentaDAO cuentaDAO;
    private PnlOperaciones vista;
    private CtrlSolicitudes ctrlSolicitudes;

    public CtrlOperaciones() {

        this.servicio = new OperacionBancariaServicio();
        this.cuentaDAO = new CuentaDAO();
        this.vista = null;
        this.ctrlSolicitudes = null;
    }

    public CtrlOperaciones(
            PnlOperaciones vista,
            CtrlSolicitudes ctrlSolicitudes) {
        this();
        if (vista == null || ctrlSolicitudes == null) {
            throw new IllegalArgumentException(
                    "La vista y el controlador de solicitudes son necesarios.");
        }
        this.vista = vista;
        this.ctrlSolicitudes = ctrlSolicitudes;
        configurarEventos();
        cargarCuentas();
    }

    private void configurarEventos() {

        vista.getRbtDeposito().addActionListener(e ->
                vista.actualizarCamposPorTipo());

        vista.getRbtRetiro().addActionListener(e ->
                vista.actualizarCamposPorTipo());

        vista.getRbtTransferencia().addActionListener(e ->
                vista.actualizarCamposPorTipo());

        vista.getBtnEjecutar().addActionListener(e ->
                ejecutarDesdeVista());

        vista.getBtnAgregarSolicitud().addActionListener(e ->
                agregarSolicitudDesdeVista());
    }

    private void cargarCuentas() {
        JComboBox comboOrigen = vista.getCmbCuentaOrigen();
        JComboBox comboDestino = vista.getCmbCuentaDestino();
        comboOrigen.removeAllItems();
        comboDestino.removeAllItems();
        try {
            List<Cuenta> cuentas = cuentaDAO.listar(null);
            for (Cuenta cuenta : cuentas) {
                if ("ACTIVA".equals(cuenta.getEstado())) {
                    comboOrigen.addItem(cuenta);
                    comboDestino.addItem(cuenta);
                }
            }
            comboOrigen.setSelectedIndex(-1);
            comboDestino.setSelectedIndex(-1);
            if (comboOrigen.getItemCount() == 0) {
                JOptionPane.showMessageDialog(
                        vista,
                        "No existen cuentas activas disponibles.",
                        "Cuentas",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    vista,
                    "Error al cargar las cuentas: " + e.getMessage(),
                    "Error de base de datos",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private Integer obtenerIdCuenta(
            JComboBox combo,
            String nombreCuenta) {
        Object seleccion = combo.getSelectedItem();
        if (seleccion == null) {
            throw new IllegalArgumentException(
                    "Seleccione " + nombreCuenta + ".");
        }
        if (!(seleccion instanceof Cuenta)) {
            throw new IllegalArgumentException(
                    "La cuenta seleccionada no es valida.");
        }
        Cuenta cuenta = (Cuenta) seleccion;
        return cuenta.getIdCuenta();
    }

    private Integer[] obtenerCuentasSeleccionadas(
            TipoOperacion tipo) {
        Integer origen = null;
        Integer destino = null;
        switch (tipo) {
            case DEPOSITO:
                destino = obtenerIdCuenta(
                        vista.getCmbCuentaDestino(),
                        "una cuenta de destino"
                );
                break;
            case RETIRO:
                origen = obtenerIdCuenta(
                        vista.getCmbCuentaOrigen(),
                        "una cuenta de origen"
                );
                break;
            case TRANSFERENCIA:
                origen = obtenerIdCuenta(
                        vista.getCmbCuentaOrigen(),
                        "una cuenta de origen"
                );
                destino = obtenerIdCuenta(
                        vista.getCmbCuentaDestino(),
                        "una cuenta de destino"
                );
                break;
        }
        return new Integer[]{origen, destino};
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

    private void ejecutarDesdeVista() {
        try {
            TipoOperacion tipo = vista.obtenerTipoOperacion();
            Integer[] cuentas = obtenerCuentasSeleccionadas(tipo);
            boolean simularError =
                    vista.getChkSimularError().isSelected();
            ResultadoOperacion resultado = ejecutarOperacion(
                    tipo,
                    cuentas[0],
                    cuentas[1],
                    vista.getTxtMonto().getText(),
                    simularError
            );
            if (resultado.getEstado() == EstadoMovimiento.APLICADO) {
                JOptionPane.showMessageDialog(
                        vista,
                        resultado.getDetalle(),
                        "Operacion exitosa",
                        JOptionPane.INFORMATION_MESSAGE
                );
                vista.limpiarCampos();
                cargarCuentas();
            } else {
                JOptionPane.showMessageDialog(
                        vista,
                        resultado.getDetalle(),
                        "Operacion rechazada",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    vista,
                    e.getMessage(),
                    "Validacion",
                    JOptionPane.WARNING_MESSAGE
            );
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    vista,
                    "Error al ejecutar la operacion: " + e.getMessage(),
                    "Error de base de datos",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void agregarSolicitudDesdeVista() {
        try {
            TipoOperacion tipo = vista.obtenerTipoOperacion();
            Integer[] cuentas = obtenerCuentasSeleccionadas(tipo);
            ctrlSolicitudes.agregarSolicitud(
                    tipo,
                    cuentas[0],
                    cuentas[1],
                    vista.getTxtMonto().getText()
            );
            JOptionPane.showMessageDialog(
                    vista,
                    "La solicitud fue agregada correctamente.",
                    "Solicitud registrada",
                    JOptionPane.INFORMATION_MESSAGE
            );
            vista.limpiarCampos();
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(
                    vista,
                    e.getMessage(),
                    "Solicitud",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }
}
