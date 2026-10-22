/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

/**
 *
 * @author Cristhofer Rojas
 */
import org.junit.Test;

public class LoginControllerTest {

    @Test
    public void testValidarCredencialesCorrectas() {
        LoginController login = new LoginController();
        boolean resultado = login.validarCredenciales("admin", "123456");
        
        if (!resultado) {
            throw new AssertionError("Esperábamos acceso concedido (true) pero el controlador devolvió (false).");
        }
    }

    public static void main(String[] args) {
        System.out.println("--- INICIANDO CICLO TDD ---");
        try {
            new LoginControllerTest().testValidarCredencialesCorrectas();
            System.out.println("ESTADO: VERDE (Prueba superada con exito)");
        } catch (AssertionError e) {
            System.err.println("ESTADO: ROJO (La prueba fallo como se esperaba en TDD)");
            System.err.println("Motivo: " + e.getMessage());
        }
    }
}