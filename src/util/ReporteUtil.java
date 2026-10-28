/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

/**
 *
 * @author Cristhofer Rojas
 */
public class ReporteUtil {
    
    public static double calcularIGV(double subtotal) {
        if (subtotal < 0) return 0;
        return subtotal * 0.18;
    }

    public static double calcularTotal(double subtotal, double igv) {
        if (subtotal < 0) return 0;
        return subtotal + igv;
    }

    public static boolean validarRangoFechas(String inicio, String fin) {
        return inicio != null && fin != null && !inicio.isEmpty() && !fin.isEmpty();
    }
}