package app;

import vistas.LoginView;

public class Main {
    public static void main(String[] args) {
        LoginView login = new LoginView();
        login.setVisible(true);
        login.setLocationRelativeTo(null); 
    }
}