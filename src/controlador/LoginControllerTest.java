/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

/**
 *
 * @author Cristhofer Rojas
 */
import dao.UsuarioDAO;
import org.junit.Test;

public class LoginControllerTest {

    @Test
    public void testValidarCredencialesCorrectas() {
        UsuarioDAO dao = new UsuarioDAO();
        String[] resultado = dao.validarLogin("admin", "123456");

        if (resultado == null) {
            throw new AssertionError("Esperabamos acceso concedido pero devolvio null.");
        }
    }

    public static void main(String[] args) {
        System.out.println("--- INICIANDO CICLO TDD ---");
        try {
            new LoginControllerTest().testValidarCredencialesCorrectas();
            System.out.println("ESTADO: VERDE (Prueba superada)");
        } catch (AssertionError e) {
            System.err.println("ESTADO: ROJO");
            System.err.println("Motivo: " + e.getMessage());
        }
    }
}