/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author Cristhofer Rojas
 */
public class Mecanico {
    private int id;
    private String nombres;

    public Mecanico(int id, String nombres) {
        this.id = id;
        this.nombres = nombres;
    }

    public int getId() { return id; }
    public String getNombres() { return nombres; }

    @Override
    public String toString() {
        return nombres;
    }
}