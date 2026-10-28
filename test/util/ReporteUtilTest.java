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

public class ReporteUtilTest {

    @Test
    public void testCalcularIGV() {
        double igv = ReporteUtil.calcularIGV(100.0);
        assertEquals(18.0, igv, 0.01);
    }

    @Test
    public void testCalcularIGVNegativo() {
        double igv = ReporteUtil.calcularIGV(-50.0);
        assertEquals(0.0, igv, 0.01);
    }

    @Test
    public void testCalcularTotal() {
        double total = ReporteUtil.calcularTotal(100.0, 18.0);
        assertEquals(118.0, total, 0.01);
    }

    @Test
    public void testValidarFechas() {
        assertTrue(ReporteUtil.validarRangoFechas("2026-10-01", "2026-10-27"));
    }
}
