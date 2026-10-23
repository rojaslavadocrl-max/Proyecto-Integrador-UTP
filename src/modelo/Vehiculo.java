/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author Cristhofer Rojas
 */
public class Vehiculo {
    private String placa;
    private String marca;
    private String modelo;
    private String dniCliente;
    private String motivoIngreso;

    public Vehiculo() {
    }

    public Vehiculo(String placa, String marca, String modelo, String dniCliente, String motivoIngreso) {
        this.placa = placa;
        this.marca = marca;
        this.modelo = modelo;
        this.dniCliente = dniCliente;
        this.motivoIngreso = motivoIngreso;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getDniCliente() {
        return dniCliente;
    }

    public void setDniCliente(String dniCliente) {
        this.dniCliente = dniCliente;
    }

    public String getMotivoIngreso() {
        return motivoIngreso;
    }

    public void setMotivoIngreso(String motivoIngreso) {
        this.motivoIngreso = motivoIngreso;
    }
}