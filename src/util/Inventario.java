/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

/**
 *
 * @author Cristhofer Rojas
 */
public class Inventario {
    
    public static boolean validarStock(int stockActual, int cantidadRequerida) {
        return stockActual >= cantidadRequerida && cantidadRequerida > 0;
    }

    public static boolean validarPrecio(double precio) {
        return precio > 0.0;
    }
}