package com.example.ferreteria.modelo;

public class HerElectrica extends Producto {

    public static final String TIPO = "Herramienta eléctrica";
    private static final double RECARGO_VENTA = 1.35;

    private int potencia;
    private int voltaje;

    public HerElectrica(String codigo, String nombre, String marca, double precioCompra, int stock, Proveedor proveedor, int potencia, int voltaje) throws IllegalAccessException {
        super(codigo, nombre, marca, precioCompra, stock, proveedor);
        setPotencia(potencia);
        setVoltaje(voltaje);
    }

    public HerElectrica(String codigo, String nombre, String marca, double precioCompra, int stock, EstadoProducto estado, Proveedor proveedor, int potencia, int voltaje) throws IllegalAccessException {
        super(codigo, nombre, marca, precioCompra, stock, estado, proveedor);
        setPotencia(potencia);
        setVoltaje(voltaje);
    }

    public int getPotencia() {
        return potencia;
    }

    public void setPotencia(int potencia) throws IllegalAccessException {
        if (potencia < 100 || potencia > 3000) {
            throw new IllegalAccessException("La potencia debe estar entre 100 y 3000 W.");
        }
        this.potencia = potencia;
    }

    public int getVoltaje() {
        return voltaje;
    }

    public void setVoltaje(int voltaje) throws IllegalAccessException {
        if (voltaje != 110 && voltaje != 220) {
            throw new IllegalAccessException("El voltaje debe ser 110 V o 220 V.");
        }
        this.voltaje = voltaje;
    }

    @Override
    public double calcularPrecioVenta() {
        return getPrecioCompra() * RECARGO_VENTA;
    }
}