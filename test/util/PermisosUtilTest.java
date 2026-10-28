/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

/**
 *
 * @author Cristhofer Rojas
 */
import org.junit.Test;
import static org.junit.Assert.*;

public class PermisosUtilTest {

    @Test
    public void testAccesoAdminTotal() {
        assertTrue(PermisosUtil.verificarAccesoRol("Administrador", "Reportes"));
    }

    @Test
    public void testAccesoMecanicoValido() {
        assertTrue(PermisosUtil.verificarAccesoRol("Mecanico", "Taller"));
    }

    @Test
    public void testAccesoMecanicoInvalido() {
        assertFalse(PermisosUtil.verificarAccesoRol("Mecanico", "Reportes"));
    }

    @Test
    public void testAccesoRecepcionValido() {
        assertTrue(PermisosUtil.verificarAccesoRol("Recepcion", "Cola"));
    }

    @Test
    public void testAccesoRolNulo() {
        assertFalse(PermisosUtil.verificarAccesoRol(null, "Taller"));
    }
}