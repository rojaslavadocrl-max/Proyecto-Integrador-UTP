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

public class InventarioTest {

    @Test
    public void testStockSuficiente() {
        assertTrue(Inventario.validarStock(10, 2));
    }

    @Test
    public void testStockInsuficiente() {
        assertFalse(Inventario.validarStock(3, 5));
    }

    @Test
    public void testPrecioValido() {
        assertTrue(Inventario.validarPrecio(45.50));
    }

    @Test
    public void testPrecioInvalidoNegativo() {
        assertFalse(Inventario.validarPrecio(-10.0));
    }
}