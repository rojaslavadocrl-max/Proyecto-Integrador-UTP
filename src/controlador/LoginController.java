/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

/**
 *
 * @author Cristhofer Rojas
 */
public class LoginController {
    
    public boolean validarCredenciales(String usuario, String password) {
        if (usuario.equals("admin") && password.equals("123456")) {
            return true;
        }
        return false;
    }
}