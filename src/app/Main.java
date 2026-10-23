package app;

import com.formdev.flatlaf.FlatLightLaf;
import controlador.LoginController;
import dao.UsuarioDAO;
import javax.swing.UIManager;
import vistas.LoginView;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            System.err.println("No se pudo iniciar FlatLaf");
        }
        
        java.awt.EventQueue.invokeLater(() -> {
            LoginView vista = new LoginView();
            UsuarioDAO dao = new UsuarioDAO();
            LoginController controlador = new LoginController(vista, dao);
            vista.setVisible(true);
        });
    }
}