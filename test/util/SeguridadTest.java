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

public class SeguridadTest {

    @Test
    public void testLongitudMinimaPassword() {
        boolean esSegura = Seguridad.esPasswordSegura("admin123");
        assertTrue(esSegura);
    }

    @Test
    public void testPasswordVaciaEsInvalida() {
        boolean esValida = Seguridad.esPasswordValida("");
        assertFalse(esValida);
    }
}