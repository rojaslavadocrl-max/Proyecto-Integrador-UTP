/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author Cristhofer Rojas
 */
import java.time.LocalDateTime;

public class ResumenCliente {

    public static final int DIAS_INACTIVIDAD = 90;
    public static final int COMPRAS_PARA_DESCUENTO = 5;
    public static final int PORCENTAJE_DESCUENTO = 10;

    private final int compras;
    private final double totalGastado;
    private final LocalDateTime ultimaCompra;

    public ResumenCliente(int compras, double totalGastado, LocalDateTime ultimaCompra) {
        this.compras = compras;
        this.totalGastado = totalGastado;
        this.ultimaCompra = ultimaCompra;
    }

    public static ResumenCliente vacio() {
        return new ResumenCliente(0, 0.0, null);
    }

    public int getCompras() {
        return compras;
    }

    public double getTotalGastado() {
        return totalGastado;
    }

    public LocalDateTime getUltimaCompra() {
        return ultimaCompra;
    }

    public boolean isActivo() {
        return isActivo(LocalDateTime.now());
    }

    public boolean isActivo(LocalDateTime ahora) {
        return ultimaCompra != null
                && ultimaCompra.isAfter(ahora.minusDays(DIAS_INACTIVIDAD));
    }

    public boolean tieneDescuento() {
        return compras >= COMPRAS_PARA_DESCUENTO;
    }

    public int comprasFaltantes() {
        return Math.max(0, COMPRAS_PARA_DESCUENTO - compras);
    }
}