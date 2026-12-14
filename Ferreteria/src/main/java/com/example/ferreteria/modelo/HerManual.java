package com.example.ferreteria.modelo;

public class HerManual extends Producto{

    public static final String TIPO = "Herramienta manual";
    private static final double COSTO_BASE = 15000;
    private static final double RECARGO = 0.25;

    private String fabricacion;
    private String mango;

    public HerManual(String codigo, String nombre, String marca, double precioCompra, int stock, boolean estado, Proveedor proveedor, String fabricacion, String mango) {
        super(codigo, nombre, marca, precioCompra, stock, estado, proveedor);
        setFabricacion(fabricacion);
        setMango(mango);
    }

    public String getMango() {return mango;}

    public void setMango(String mango) {
        if (mango == null || mango.isBlank()) {
            throw new IllegalArgumentException("El tipo de mango no puede estar vacío.");
        }
        this.mango = mango.trim();
    }

    public String getFabricacion() {return fabricacion;}

    public void setFabricacion(String fabricacion) {
        if (fabricacion == null || fabricacion.isBlank()) {
            throw new IllegalArgumentException("El material de fabricación no puede estar vacío.");
        }
        this.fabricacion = fabricacion.trim();
    }

    @Override
    public double calcularCostoProducto() {
        double costo = COSTO_BASE;
        costo += COSTO_BASE * RECARGO;
        return costo;
    }
}
