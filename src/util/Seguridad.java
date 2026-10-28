/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

/**
 *
 * @author Cristhofer Rojas
 */
public class Seguridad {

    public static boolean esPasswordSegura(String password) {
        return password != null && password.length() >= 6;
    }

    public static boolean esPasswordValida(String password) {
        return password != null && !password.trim().isEmpty();
    }
}