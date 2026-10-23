/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vistas;

/**
 *
 * @author Cristhofer Rojas
 */
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

public class RegistroAdminView extends JFrame {

    private JTextField txtNombres;
    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JTextField txtCodigoSecreto;
    private JButton btnSolicitarCodigo;
    private JButton btnRegistrar;
    private JLabel lblVolverLogin;

    public RegistroAdminView() {
        setTitle("MotorCorp - Registro de Administrador");
        setSize(900, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.WHITE);
        initUI();
    }

    private void initUI() {
        setLayout(new GridBagLayout());
        
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(Color.WHITE);
        panelForm.setPreferredSize(new Dimension(460, 600));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 5, 0);

        JLabel lblAcceso = new JLabel("NUEVO USUARIO");
        lblAcceso.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblAcceso.setForeground(new Color(214, 43, 40)); 
        panelForm.add(lblAcceso, gbc);
        gbc.gridy++;

        JLabel lblTitulo = new JLabel("Crear cuenta de Admin");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblTitulo.setForeground(new Color(30, 41, 59));
        panelForm.add(lblTitulo, gbc);
        gbc.gridy++;

        JLabel lblSubtitulo = new JLabel("Completa tus datos para solicitar acceso.");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(new Color(148, 163, 184));
        gbc.insets = new Insets(0, 0, 25, 0);
        panelForm.add(lblSubtitulo, gbc);
        gbc.gridy++;

        JLabel lblNombres = new JLabel("Nombres Completos");
        lblNombres.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblNombres.setForeground(new Color(71, 85, 105));
        gbc.insets = new Insets(0, 0, 5, 0);
        panelForm.add(lblNombres, gbc);
        gbc.gridy++;
        
        txtNombres = new JTextField();
        txtNombres.putClientProperty("JTextField.placeholderText", "Ej. Cristhofer Rojas");
        estilizarCampoTexto(txtNombres);
        gbc.insets = new Insets(0, 0, 15, 0);
        panelForm.add(txtNombres, gbc);
        gbc.gridy++;

        JPanel panelFilaDos = new JPanel(new GridLayout(1, 2, 15, 0));
        panelFilaDos.setBackground(Color.WHITE);
        
        JPanel panelCol1 = new JPanel(new BorderLayout(0, 5));
        panelCol1.setBackground(Color.WHITE);
        JLabel lblUsuario = new JLabel("Nuevo Usuario");
        lblUsuario.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUsuario.setForeground(new Color(71, 85, 105));
        txtUsuario = new JTextField();
        txtUsuario.putClientProperty("JTextField.placeholderText", "Ej. crojas");
        estilizarCampoTextoReducido(txtUsuario);
        panelCol1.add(lblUsuario, BorderLayout.NORTH);
        panelCol1.add(txtUsuario, BorderLayout.CENTER);

        JPanel panelCol2 = new JPanel(new BorderLayout(0, 5));
        panelCol2.setBackground(Color.WHITE);
        JLabel lblPassword = new JLabel("Contraseña");
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPassword.setForeground(new Color(71, 85, 105));
        txtPassword = new JPasswordField();
        txtPassword.putClientProperty("JTextField.placeholderText", "Crea tu clave");
        estilizarCampoTextoReducido(txtPassword);
        panelCol2.add(lblPassword, BorderLayout.NORTH);
        panelCol2.add(txtPassword, BorderLayout.CENTER);

        panelFilaDos.add(panelCol1);
        panelFilaDos.add(panelCol2);
        
        gbc.insets = new Insets(0, 0, 25, 0);
        panelForm.add(panelFilaDos, gbc);
        gbc.gridy++;

        JPanel panelSeparador = new JPanel(new BorderLayout());
        panelSeparador.setBackground(Color.WHITE);
        JSeparator sepIzq = new JSeparator();
        JSeparator sepDer = new JSeparator();
        JLabel lblO = new JLabel("  Autorización de Gerencia  ");
        lblO.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblO.setForeground(new Color(148, 163, 184));
        panelSeparador.add(sepIzq, BorderLayout.WEST);
        panelSeparador.add(lblO, BorderLayout.CENTER);
        panelSeparador.add(sepDer, BorderLayout.EAST);
        
        gbc.insets = new Insets(5, 0, 15, 0);
        panelForm.add(panelSeparador, gbc);
        gbc.gridy++;

        btnSolicitarCodigo = new JButton("Solicitar Token al Gerente");
        btnSolicitarCodigo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSolicitarCodigo.setForeground(new Color(30, 41, 59));
        btnSolicitarCodigo.setBackground(new Color(241, 245, 249));
        btnSolicitarCodigo.setFocusPainted(false);
        btnSolicitarCodigo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSolicitarCodigo.setPreferredSize(new Dimension(460, 45));
        btnSolicitarCodigo.putClientProperty("JButton.buttonType", "roundRect");
        
        gbc.insets = new Insets(0, 0, 15, 0);
        panelForm.add(btnSolicitarCodigo, gbc);
        gbc.gridy++;

        txtCodigoSecreto = new JTextField();
        txtCodigoSecreto.putClientProperty("JTextField.placeholderText", "Ingresa el código MC-XXXX recibido");
        txtCodigoSecreto.setHorizontalAlignment(JTextField.CENTER);
        estilizarCampoTexto(txtCodigoSecreto);
        txtCodigoSecreto.setEnabled(false); 
        gbc.insets = new Insets(0, 0, 25, 0);
        panelForm.add(txtCodigoSecreto, gbc);
        gbc.gridy++;

        btnRegistrar = new JButton("Confirmar Registro");
        btnRegistrar.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.setBackground(new Color(214, 43, 40)); 
        btnRegistrar.setFocusPainted(false);
        btnRegistrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRegistrar.setPreferredSize(new Dimension(460, 45));
        btnRegistrar.putClientProperty("JButton.buttonType", "roundRect");
        btnRegistrar.setEnabled(false);

        btnRegistrar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { if(btnRegistrar.isEnabled()) btnRegistrar.setBackground(new Color(185, 28, 28)); }
            @Override
            public void mouseExited(MouseEvent e) { if(btnRegistrar.isEnabled()) btnRegistrar.setBackground(new Color(214, 43, 40)); }
        });
        
        gbc.insets = new Insets(0, 0, 20, 0);
        panelForm.add(btnRegistrar, gbc);
        gbc.gridy++;

        JPanel panelFooter = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        panelFooter.setBackground(Color.WHITE);
        JLabel lblPregunta = new JLabel("¿Ya tienes una cuenta? ");
        lblPregunta.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblPregunta.setForeground(new Color(148, 163, 184));
        
        lblVolverLogin = new JLabel("Iniciar Sesión");
        lblVolverLogin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblVolverLogin.setForeground(new Color(214, 43, 40));
        lblVolverLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        panelFooter.add(lblPregunta);
        panelFooter.add(lblVolverLogin);
        gbc.insets = new Insets(0, 0, 20, 0);
        panelForm.add(panelFooter, gbc);

        add(panelForm);
    }

    private void estilizarCampoTexto(JTextField campo) {
        campo.setPreferredSize(new Dimension(460, 40));
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.putClientProperty("JComponent.roundRect", true);
    }

    private void estilizarCampoTextoReducido(JTextField campo) {
        campo.setPreferredSize(new Dimension(220, 40));
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.putClientProperty("JComponent.roundRect", true);
    }

    public JTextField getTxtNombres() { return txtNombres; }
    public JTextField getTxtUsuario() { return txtUsuario; }
    public JPasswordField getTxtPassword() { return txtPassword; }
    public JTextField getTxtCodigoSecreto() { return txtCodigoSecreto; }
    public JButton getBtnSolicitarCodigo() { return btnSolicitarCodigo; }
    public JButton getBtnRegistrar() { return btnRegistrar; }
    public JLabel getLblVolverLogin() { return lblVolverLogin; }

    public static void main(String args[]) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {}
        
        java.awt.EventQueue.invokeLater(() -> {
            new RegistroAdminView().setVisible(true);
        });
    }
}