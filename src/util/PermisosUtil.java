/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

/**
 *
 * @author Cristhofer Rojas
 */
public class PermisosUtil {
    public static boolean verificarAccesoRol(String rol, String seccion) {
        if (rol == null || seccion == null) return false;
        if (rol.equalsIgnoreCase("Administrador")) return true;
        if (rol.equalsIgnoreCase("Mecanico") && (seccion.equals("Taller") || seccion.equals("Inventario"))) return true;
        if (rol.equalsIgnoreCase("Recepcion") && (seccion.equals("Clientes") || seccion.equals("Cola"))) return true;
        return false;
    }
}