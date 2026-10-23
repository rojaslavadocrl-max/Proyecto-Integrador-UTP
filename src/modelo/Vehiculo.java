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
    private String estado;
    private String fechaRegistro;

    public Vehiculo() {}

    public Vehiculo(String placa, String marca, String modelo, String dniCliente, String motivoIngreso, String estado, String fechaRegistro) {
        this.placa = placa;
        this.marca = marca;
        this.modelo = modelo;
        this.dniCliente = dniCliente;
        this.motivoIngreso = motivoIngreso;
        this.estado = estado;
        this.fechaRegistro = fechaRegistro;
    }

    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public String getDniCliente() { return dniCliente; }
    public void setDniCliente(String dniCliente) { this.dniCliente = dniCliente; }

    public String getMotivoIngreso() { return motivoIngreso; }
    public void setMotivoIngreso(String motivoIngreso) { this.motivoIngreso = motivoIngreso; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(String fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}