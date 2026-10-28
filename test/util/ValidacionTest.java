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

public class ValidacionTest {

    @Test
    public void dniDe8DigitosEsValido() {
        assertTrue(Validador.esDniValido("12345678"));
    }

    @Test
    public void dniConLetrasEsInvalido() {
        assertFalse(Validador.esDniValido("1234567A"));
    }

    @Test
    public void dniDeMenosDe8DigitosEsInvalido() {
        assertFalse(Validador.esDniValido("1234567"));
    }

    @Test
    public void celularDe9DigitosQueEmpiezaEn9EsValido() {
        assertTrue(Validador.esCelularValido("987654321"));
    }

    @Test
    public void celularQueNoEmpiezaEn9EsInvalido() {
        assertFalse(Validador.esCelularValido("887654321"));
    }

    @Test
    public void correoConArrobaYPuntoEsValido() {
        assertTrue(Validador.esCorreoValido("cliente@gmail.com"));
    }

    @Test
    public void correoSinArrobaEsInvalido() {
        assertFalse(Validador.esCorreoValido("cliente.gmail.com"));
    }
}