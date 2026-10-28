/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

/**
 *
 * @author Cristhofer Rojas
 */
public class Validador {

    public static boolean esDniValido(String dni) {
        return dni != null && dni.matches("\\d{8}");
    }

    public static boolean esCelularValido(String celular) {
        return celular != null && celular.matches("9\\d{8}");
    }

    public static boolean esCorreoValido(String correo) {
        return correo != null && correo.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$");
    }
}