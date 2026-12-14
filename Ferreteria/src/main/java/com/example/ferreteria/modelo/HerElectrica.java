package com.example.ferreteria.modelo;

public class HerElectrica extends Producto {

    public static final String TIPO = "Herramienta eléctrica";
    private static final double COSTO_BASE = 200000;
    private static final double RECARGO = 0.35;

    private int potencia;
    private int voltaje;

    public HerElectrica(String codigo, String nombre, String marca, double precioCompra, int stock, boolean estado, Proveedor proveedor, int potencia, int voltaje) throws IllegalAccessException {
        super(codigo, nombre, marca, precioCompra, stock, estado, proveedor);
        setPotencia(potencia);
        setVoltaje(voltaje);
    }

    public int getPotencia() {
        return potencia;
    }

    public void setPotencia(int potencia) throws IllegalAccessException {
        if (potencia < 100) {
            throw new IllegalAccessException("La potencia debe ser mayor o igual a 100");
        } else if (potencia > 3000) {
            throw new IllegalAccessException("La potencia debe ser menor o igual a 3000");
        }
        this.potencia = potencia;
    }

    public int getVoltaje() {
        return voltaje;
    }

    public void setVoltaje(int voltaje) throws IllegalAccessException {
        if (voltaje < 110) {
            throw new IllegalAccessException("El voltaje debe ser mayor o igual a 110");
        } else if (voltaje > 220) {
            throw new IllegalAccessException("El voltaje debe ser menor o igual a 220");
        }
        this.voltaje = voltaje;
    }

    @Override
    public double calcularCostoProducto() {
        double costo = COSTO_BASE;
        costo += COSTO_BASE * RECARGO;
        return costo;
    }
}
