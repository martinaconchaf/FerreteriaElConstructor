package com.example.ferreteria.modelo;

import java.util.Set;

public class HerManual extends Producto {

    public static final String TIPO = "Herramienta manual";
    private static final double RECARGO_VENTA = 1.25;
    private static final Set<String> MATERIALES_VALIDOS = Set.of("acero", "aluminio", "plástico", "plastico");
    private static final Set<String> MANGOS_VALIDOS = Set.of("madera", "goma", "plástico", "plastico");

    private String fabricacion;
    private String mango;

    public HerManual(String codigo, String nombre, String marca, double precioCompra, int stock, Proveedor proveedor, String fabricacion, String mango) {
        super(codigo, nombre, marca, precioCompra, stock, proveedor);
        setFabricacion(fabricacion);
        setMango(mango);
    }

    public HerManual(String codigo, String nombre, String marca, double precioCompra, int stock, EstadoProducto estado, Proveedor proveedor, String fabricacion, String mango) {
        super(codigo, nombre, marca, precioCompra, stock, estado, proveedor);
        setFabricacion(fabricacion);
        setMango(mango);
    }

    public String getMango() {
        return mango;
    }

    public void setMango(String mango) {
        if (mango == null || mango.isBlank()) {
            throw new IllegalArgumentException("El tipo de mango no puede estar vacío.");
        }
        String limpio = mango.trim();
        if (!MANGOS_VALIDOS.contains(limpio.toLowerCase())) {
            throw new IllegalArgumentException("El mango debe ser: madera, goma o plástico.");
        }
        this.mango = limpio;
    }

    public String getFabricacion() {
        return fabricacion;
    }

    public void setFabricacion(String fabricacion) {
        if (fabricacion == null || fabricacion.isBlank()) {
            throw new IllegalArgumentException("El material de fabricación no puede estar vacío.");
        }
        String limpio = fabricacion.trim();
        if (!MATERIALES_VALIDOS.contains(limpio.toLowerCase())) {
            throw new IllegalArgumentException("El material de fabricación debe ser: acero, aluminio o plástico.");
        }
        this.fabricacion = limpio;
    }

    @Override
    public double calcularPrecioVenta() {
        return getPrecioCompra() * RECARGO_VENTA;
    }
}