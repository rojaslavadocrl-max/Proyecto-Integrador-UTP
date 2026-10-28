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

public class ClienteTest {

    @Test
    public void testDniValido() {
        assertTrue(Cliente.esDniValido("45678912"));
    }

    @Test
    public void testDniInvalidoLetras() {
        assertFalse(Cliente.esDniValido("4567891A"));
    }

    @Test
    public void testNombreValido() {
        assertTrue(Cliente.esNombreValido("Carlos Ruiz"));
    }

    @Test
    public void testNombreVacio() {
        assertFalse(Cliente.esNombreValido(""));
    }
}