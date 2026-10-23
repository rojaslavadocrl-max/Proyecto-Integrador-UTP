package vistas;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

public class LoginView extends JFrame {

    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JButton btnIngresar;
    private JLabel lblRegistrarse;

    public LoginView() {
        setTitle("MotorCorp - Inicio de Sesión");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.WHITE);
        
        initUI();
    }

    private void initUI() {
        setLayout(new GridBagLayout()); 
        
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(Color.WHITE);
        panelForm.setPreferredSize(new Dimension(420, 500));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 5, 0);

        JLabel lblAcceso = new JLabel("ACCESO AL SISTEMA");
        lblAcceso.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblAcceso.setForeground(new Color(214, 43, 40)); 
        panelForm.add(lblAcceso, gbc);
        gbc.gridy++;

        JLabel lblBienvenido = new JLabel("Bienvenido de nuevo");
        lblBienvenido.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblBienvenido.setForeground(new Color(30, 41, 59));
        panelForm.add(lblBienvenido, gbc);
        gbc.gridy++;

        JLabel lblSubtitulo = new JLabel("Ingresa tus credenciales para acceder a MotorCorp.");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(new Color(148, 163, 184));
        gbc.insets = new Insets(0, 0, 30, 0);
        panelForm.add(lblSubtitulo, gbc);
        gbc.gridy++;

        JLabel lblUsuario = new JLabel("Usuario");
        lblUsuario.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUsuario.setForeground(new Color(71, 85, 105));
        gbc.insets = new Insets(0, 0, 5, 0);
        panelForm.add(lblUsuario, gbc);
        gbc.gridy++;
        
        txtUsuario = new JTextField();
        txtUsuario.putClientProperty("JTextField.placeholderText", "Ingresa tu usuario");
        estilizarCampoTexto(txtUsuario);
        gbc.insets = new Insets(0, 0, 15, 0);
        panelForm.add(txtUsuario, gbc);
        gbc.gridy++;

        JLabel lblContrasena = new JLabel("Contraseña");
        lblContrasena.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblContrasena.setForeground(new Color(71, 85, 105));
        gbc.insets = new Insets(0, 0, 5, 0);
        panelForm.add(lblContrasena, gbc);
        gbc.gridy++;
        
        txtPassword = new JPasswordField();
        txtPassword.putClientProperty("JTextField.placeholderText", "Ingresa tu contraseña");
        estilizarCampoTexto(txtPassword);
        gbc.insets = new Insets(0, 0, 15, 0);
        panelForm.add(txtPassword, gbc);
        gbc.gridy++;

        JPanel panelOpciones = new JPanel(new BorderLayout());
        panelOpciones.setBackground(Color.WHITE);
        JCheckBox chkRecordarme = new JCheckBox("Recordarme");
        chkRecordarme.setBackground(Color.WHITE);
        chkRecordarme.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkRecordarme.setForeground(new Color(148, 163, 184));
        chkRecordarme.setFocusPainted(false);
        
        panelOpciones.add(chkRecordarme, BorderLayout.WEST);
        gbc.insets = new Insets(0, 0, 25, 0);
        panelForm.add(panelOpciones, gbc);
        gbc.gridy++;

        btnIngresar = new JButton("Ingresar   \u2192"); 
        btnIngresar.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnIngresar.setForeground(Color.WHITE);
        btnIngresar.setBackground(new Color(214, 43, 40)); 
        btnIngresar.setFocusPainted(false);
        btnIngresar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnIngresar.setPreferredSize(new Dimension(420, 45));
        btnIngresar.putClientProperty("JButton.buttonType", "roundRect");

        btnIngresar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { btnIngresar.setBackground(new Color(185, 28, 28)); }
            @Override
            public void mouseExited(MouseEvent e) { btnIngresar.setBackground(new Color(214, 43, 40)); }
        });
        gbc.insets = new Insets(0, 0, 20, 0);
        panelForm.add(btnIngresar, gbc);
        gbc.gridy++;

        JPanel panelRegistro = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        panelRegistro.setBackground(Color.WHITE);
        JLabel lblPregunta = new JLabel("¿Aún no tienes una cuenta? ");
        lblPregunta.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblPregunta.setForeground(new Color(148, 163, 184));
        
        lblRegistrarse = new JLabel("Registrarse");
        lblRegistrarse.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblRegistrarse.setForeground(new Color(214, 43, 40));
        lblRegistrarse.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        panelRegistro.add(lblPregunta);
        panelRegistro.add(lblRegistrarse);
        gbc.insets = new Insets(0, 0, 40, 0);
        panelForm.add(panelRegistro, gbc);
        gbc.gridy++;

        JLabel lblFooter = new JLabel("Acceso seguro y protegido");
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblFooter.setForeground(new Color(203, 213, 225));
        lblFooter.setHorizontalAlignment(SwingConstants.CENTER);
        panelForm.add(lblFooter, gbc);

        add(panelForm);
    }

    private void estilizarCampoTexto(JTextField campo) {
        campo.setPreferredSize(new Dimension(420, 40));
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.putClientProperty("JComponent.roundRect", true);
    }

    public JTextField getTxtUsuario() { return txtUsuario; }
    public JPasswordField getTxtPassword() { return txtPassword; }
    public JButton getBtnIngresar() { return btnIngresar; }
    public JLabel getLblRegistrarse() { return lblRegistrarse; }

    public static void main(String args[]) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            System.err.println("No se pudo iniciar FlatLaf");
        }
        
        java.awt.EventQueue.invokeLater(() -> {
            new LoginView().setVisible(true);
        });
    }
}