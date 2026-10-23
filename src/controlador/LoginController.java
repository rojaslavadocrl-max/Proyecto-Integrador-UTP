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
import com.google.common.base.Strings;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JOptionPane;
import vistas.DashboardView;
import vistas.LoginView;
import vistas.RegistroAdminView;

public class LoginController implements ActionListener {
    
    private LoginView vistaLogin;
    private UsuarioDAO usuarioDAO;

    public LoginController(LoginView vistaLogin, UsuarioDAO usuarioDAO) {
        this.vistaLogin = vistaLogin;
        this.usuarioDAO = usuarioDAO;
        
        this.vistaLogin.getBtnIngresar().addActionListener(this);
        
        this.vistaLogin.getLblRegistrarse().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                RegistroAdminView vistaRegistro = new RegistroAdminView();
                UsuarioDAO daoRegistro = new UsuarioDAO();
                new RegistroAdminController(vistaRegistro, daoRegistro);
                
                vistaRegistro.setVisible(true);
                vistaLogin.dispose();
            }
        });

        this.vistaLogin.getTxtUsuario().addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    vistaLogin.getTxtPassword().requestFocus();
                }
            }
        });

        this.vistaLogin.getTxtPassword().addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    vistaLogin.getBtnIngresar().doClick();
                }
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vistaLogin.getBtnIngresar()) {
            String user = vistaLogin.getTxtUsuario().getText();
            String pass = new String(vistaLogin.getTxtPassword().getPassword());
            
            if (Strings.isNullOrEmpty(user) || Strings.isNullOrEmpty(pass)) {
                JOptionPane.showMessageDialog(vistaLogin, "Llene todos los campos.", "Incompleto", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String[] datosUsuario = usuarioDAO.validarLogin(user, pass);
            
            if (datosUsuario != null) {
                DashboardView dashboard = new DashboardView(datosUsuario[0], datosUsuario[1]);
                dashboard.setVisible(true);
                vistaLogin.dispose(); 
            } else {
                JOptionPane.showMessageDialog(vistaLogin, "Usuario o contraseña incorrectos.", "Denegado", JOptionPane.ERROR_MESSAGE);
                vistaLogin.getTxtPassword().setText("");
                vistaLogin.getTxtPassword().requestFocus();
            }
        }
    }
}