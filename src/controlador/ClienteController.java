/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

/**
 *
 * @author Cristhofer Rojas
 */
import dao.ClienteDAO;
import modelo.Cliente;
import modelo.ResumenCliente;
import vistas.PanelClientes;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class ClienteController implements ActionListener {

    private PanelClientes vista;
    private ClienteDAO dao;
    private DefaultTableModel modelo;

    private Map<String, ResumenCliente> resumenes = new HashMap<>();

    public ClienteController(PanelClientes vista, ClienteDAO dao) {
        this.vista = vista;
        this.dao = dao;

        this.vista.getBtnRegistrar().addActionListener(this);
        this.vista.getBtnLimpiar().addActionListener(this);
        this.vista.getBtnEliminar().addActionListener(this);
        this.vista.getBtnEditar().addActionListener(this);
        this.vista.getBtnDiagnosticar().addActionListener(this);

        this.vista.getTxtBuscarDni().addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                buscarCliente();
            }
        });

        this.vista.getTablaClientes().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = vista.getTablaClientes().rowAtPoint(e.getPoint());
                if (fila > -1) {
                    String dni = vista.getTablaClientes().getValueAt(fila, 0).toString();
                    String nombres = vista.getTablaClientes().getValueAt(fila, 1).toString();
                    vista.getTxtDni().setText(dni);
                    vista.getTxtNombres().setText(nombres);
                    vista.getTxtTelefono().setText(vista.getTablaClientes().getValueAt(fila, 2).toString());
                    Object correo = vista.getTablaClientes().getValueAt(fila, 3);
                    vista.getTxtCorreo().setText(correo != null ? correo.toString() : "");
                    vista.getTxtDni().setEnabled(false);

                    cargarHistorial(dni, nombres);
                }
            }
        });

        listarClientesEnTabla();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.getBtnRegistrar()) {
            registrarNuevoCliente();
        } else if (e.getSource() == vista.getBtnLimpiar()) {
            limpiarCampos();
        } else if (e.getSource() == vista.getBtnEliminar()) {
            eliminarCliente();
        } else if (e.getSource() == vista.getBtnEditar()) {
            editarCliente();
        } else if (e.getSource() == vista.getBtnDiagnosticar()) {
            diagnosticarCliente();
        }
    }

    private void registrarNuevoCliente() {
        String dni = vista.getTxtDni().getText().trim();
        String nombres = vista.getTxtNombres().getText().trim();
        String telefono = vista.getTxtTelefono().getText().trim();
        String correo = vista.getTxtCorreo().getText().trim();

        if (!vista.getTxtDni().isEnabled()) {
            JOptionPane.showMessageDialog(vista, "Para guardar un cliente nuevo, primero presiona Limpiar.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (dni.isEmpty() || nombres.isEmpty() || telefono.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "El DNI, Nombres y Teléfono son obligatorios.");
            return;
        }
        
        if (dni.length() != 8 || !dni.matches("\\d+")) {
             JOptionPane.showMessageDialog(vista, "El DNI debe tener exactamente 8 números.");
             return;
        }
        if (nombres.length() < 3 || !nombres.matches("^[A-Za-záéíóúÁÉÍÓÚñÑ ]+$")) {
            JOptionPane.showMessageDialog(vista, "Nombre inválido.");
            return;
        }
        if (telefono.length() != 9 || !telefono.matches("\\d+") || !telefono.startsWith("9")) {
            JOptionPane.showMessageDialog(vista, "Celular inválido.");
            return;
        }

        Cliente cl = new Cliente(0, dni, nombres, telefono, correo);
        if (dao.registrarCliente(cl)) {
            JOptionPane.showMessageDialog(vista, "Cliente registrado.");
            limpiarCampos();
            listarClientesEnTabla();
        } else {
            JOptionPane.showMessageDialog(vista, "Error. Verifique si el DNI ya existe.");
        }
    }

    private void editarCliente() {
        String dni = vista.getTxtDni().getText().trim();
        String nombres = vista.getTxtNombres().getText().trim();
        String telefono = vista.getTxtTelefono().getText().trim();
        String correo = vista.getTxtCorreo().getText().trim();

        if (dni.isEmpty() || vista.getTxtDni().isEnabled()) {
            JOptionPane.showMessageDialog(vista, "Seleccione un cliente de la tabla para editar sus datos.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (nombres.isEmpty() || telefono.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Nombres y Teléfono son obligatorios.");
            return;
        }
        if (nombres.length() < 3 || !nombres.matches("^[A-Za-záéíóúÁÉÍÓÚñÑ ]+$")) {
            JOptionPane.showMessageDialog(vista, "Nombre inválido.");
            return;
        }
        if (telefono.length() != 9 || !telefono.matches("\\d+") || !telefono.startsWith("9")) {
            JOptionPane.showMessageDialog(vista, "Celular inválido.");
            return;
        }

        Cliente cl = new Cliente(0, dni, nombres, telefono, correo);
        if (dao.actualizarCliente(cl)) {
            JOptionPane.showMessageDialog(vista, "Datos del cliente actualizados.");
            limpiarCampos();
            listarClientesEnTabla();
        } else {
            JOptionPane.showMessageDialog(vista, "Error al actualizar los datos.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarCliente() {
        String dni = vista.getTxtDni().getText().trim();
        if (dni.isEmpty() || vista.getTxtDni().isEnabled()) {
            JOptionPane.showMessageDialog(vista, "Seleccione un cliente de la tabla para eliminar.");
            return;
        }
        
        int confirmacion = JOptionPane.showConfirmDialog(vista, "¿Está seguro de eliminar al cliente con DNI " + dni + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirmacion == JOptionPane.YES_OPTION) {
            if (dao.eliminarCliente(dni)) {
                JOptionPane.showMessageDialog(vista, "Cliente eliminado con éxito.");
                limpiarCampos();
                listarClientesEnTabla();
            } else {
                JOptionPane.showMessageDialog(vista, "Error al eliminar. Puede que el cliente tenga vehículos en el taller.");
            }
        }
    }

    private void diagnosticarCliente() {
        String dni = vista.getTxtDni().getText().trim();
        if (dni.isEmpty()) {
            dni = vista.getTxtBuscarDni().getText().trim();
        }

        if (dni.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Seleccione un cliente de la tabla o escriba su DNI en el buscador.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Cliente encontrado = null;
        for (Cliente c : dao.buscarClientePorDni(dni)) {
            if (c.getDni().equals(dni)) {
                encontrado = c;
                break;
            }
        }
        if (encontrado == null) {
            JOptionPane.showMessageDialog(vista, "No existe un cliente con el DNI " + dni + ". Escriba el DNI completo (8 dígitos) o seleccione uno de la tabla.", "Cliente no encontrado", JOptionPane.WARNING_MESSAGE);
            return;
        }

        resumenes = dao.obtenerResumenes();
        cargarHistorial(encontrado.getDni(), encontrado.getNombres());
        vista.getPestanas().setSelectedIndex(1);
    }

    private void cargarHistorial(String dni, String nombres) {
        ResumenCliente resumen = resumenes.getOrDefault(dni, ResumenCliente.vacio());
        List<Object[]> compras = dao.listarComprasCliente(dni);
        for (Object[] fila : compras) {
            fila[2] = limpiarDetalle((String) fila[2]);
        }
        vista.mostrarResumen(nombres, dni, resumen, compras);
    }


    static String limpiarDetalle(String texto) {
        if (texto == null) {
            return "";
        }
        String t = texto
                .replaceAll("(?i)<br\\s*/?>", " | ")
                .replaceAll("<[^>]*>", "")
                .replaceAll("[\\x{1F000}-\\x{1FFFF}\\x{2600}-\\x{27BF}\\uFE0F]", "")
                .replaceAll("\\s+", " ")
                .trim();
        while (t.endsWith("|")) {
            t = t.substring(0, t.length() - 1).trim();
        }
        return t;
    }

    private void buscarCliente() {
        String dniBuscado = vista.getTxtBuscarDni().getText().trim();
        List<Cliente> lista = dao.buscarClientePorDni(dniBuscado);
        llenarTabla(lista);
    }

    public void listarClientesEnTabla() {
        resumenes = dao.obtenerResumenes();
        List<Cliente> lista = dao.listarClientes();
        llenarTabla(lista);
    }

    private void llenarTabla(List<Cliente> lista) {
        modelo = (DefaultTableModel) vista.getTablaClientes().getModel();
        modelo.setRowCount(0);
        for (Cliente c : lista) {
            ResumenCliente r = resumenes.getOrDefault(c.getDni(), ResumenCliente.vacio());
            String estado = r.isActivo()
                    ? "<html><font color='#10b981'>●</font> Activo</html>"
                    : "<html><font color='#ef4444'>●</font> Inactivo</html>";
            modelo.addRow(new Object[]{
                c.getDni(), c.getNombres(), c.getTelefono(), c.getCorreo(), r.getCompras(), estado
            });
        }
    }

    private void limpiarCampos() {
        vista.getTxtDni().setText("");
        vista.getTxtDni().setEnabled(true); 
        vista.getTxtNombres().setText("");
        vista.getTxtTelefono().setText("");
        vista.getTxtCorreo().setText("");
        vista.getTxtBuscarDni().setText("");
        vista.limpiarHistorial();
        listarClientesEnTabla();
    }
}