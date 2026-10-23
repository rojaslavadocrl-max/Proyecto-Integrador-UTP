/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

/**
 *
 * @author Cristhofer Rojas
 */
import dao.UsuarioDAO;
import vistas.LoginView;
import vistas.RegistroAdminView;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JOptionPane;
import org.apache.commons.lang3.RandomStringUtils;

public class RegistroAdminController implements ActionListener {

    private RegistroAdminView vista;
    private UsuarioDAO dao;
    private String tokenGenerado = "";
    
    private final String NUMERO_GERENTE = "51999888777"; 

    public RegistroAdminController(RegistroAdminView vista, UsuarioDAO dao) {
        this.vista = vista;
        this.dao = dao;

        this.vista.getBtnSolicitarCodigo().addActionListener(this);
        this.vista.getBtnRegistrar().addActionListener(this);

        this.vista.getLblVolverLogin().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                volverAlLogin();
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.getBtnSolicitarCodigo()) {
            solicitarToken();
        } else if (e.getSource() == vista.getBtnRegistrar()) {
            confirmarRegistro();
        }
    }

    private void solicitarToken() {
        String nombres = vista.getTxtNombres().getText().trim();
        String usuario = vista.getTxtUsuario().getText().trim();
        String password = new String(vista.getTxtPassword().getPassword());

        if (nombres.isEmpty() || usuario.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Llene todos los datos antes de solicitar el código.", "Incompleto", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String codigoAleatorio = RandomStringUtils.randomAlphanumeric(5).toUpperCase();
        tokenGenerado = "MC-" + codigoAleatorio;

        boolean enviado = enviarWhatsAppMock(NUMERO_GERENTE, "MotorCorp Security: El usuario '" + nombres + "' está intentando crear una cuenta de Administrador. Su código de autorización es: " + tokenGenerado);

        if (enviado) {
            JOptionPane.showMessageDialog(vista, "¡Token enviado al WhatsApp del Gerente General!\nPídele que te dicte el código para continuar.", "Enviado", JOptionPane.INFORMATION_MESSAGE);
            vista.getTxtCodigoSecreto().setEnabled(true);
            vista.getBtnRegistrar().setEnabled(true);
            vista.getTxtCodigoSecreto().requestFocus();
            vista.getBtnSolicitarCodigo().setEnabled(false);
            vista.getBtnSolicitarCodigo().setText("Token Enviado");
        }
    }

    private void confirmarRegistro() {
        String codigoIngresado = vista.getTxtCodigoSecreto().getText().trim();

        if (codigoIngresado.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Ingresa el código que te dictó el gerente.", "Falta Código", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (codigoIngresado.equals(tokenGenerado)) {
            String nombres = vista.getTxtNombres().getText().trim();
            String usuario = vista.getTxtUsuario().getText().trim();
            String password = new String(vista.getTxtPassword().getPassword());

            if (dao.registrarUsuario(nombres, usuario, password)) {
                JOptionPane.showMessageDialog(vista, "¡Cuenta de administrador creada con éxito!\nYa puedes iniciar sesión.", "Registro Exitoso", JOptionPane.INFORMATION_MESSAGE);
                volverAlLogin();
            }
        } else {
            JOptionPane.showMessageDialog(vista, "El código es incorrecto o falso. Acceso denegado.", "Alerta de Seguridad", JOptionPane.ERROR_MESSAGE);
            vista.getTxtCodigoSecreto().setText("");
        }
    }

    private void volverAlLogin() {
        LoginView vistaLogin = new LoginView();
        UsuarioDAO daoUsuario = new UsuarioDAO();
        new LoginController(vistaLogin, daoUsuario);
        vistaLogin.setVisible(true);
        vista.dispose();
    }

    private boolean enviarWhatsAppMock(String numero, String mensaje) {
        System.out.println("=========================================");
        System.out.println("📲 MENSAJE DE WHATSAPP SIMULADO");
        System.out.println("Para: +" + numero);
        System.out.println("Mensaje: " + mensaje);
        System.out.println("=========================================");
        return true;
    }
}