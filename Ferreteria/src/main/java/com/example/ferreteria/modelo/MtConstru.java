package com.example.ferreteria.modelo;

import java.util.Set;

public class MtConstru extends Producto {

    public static final String TIPO = "Material de construcción";
    private static final double RECARGO_VENTA = 1.20;
    private static final Set<String> UNIDADES_VALIDAS = Set.of("unidad", "metro", "kilo", "saco");

    private String unidad;
    private double peso;

    public MtConstru(String codigo, String nombre, String marca, double precioCompra, int stock, Proveedor proveedor, String unidad, double peso) {
        super(codigo, nombre, marca, precioCompra, stock, proveedor);
        setUnidad(unidad);
        setPeso(peso);
    }

    public MtConstru(String codigo, String nombre, String marca, double precioCompra, int stock, EstadoProducto estado, Proveedor proveedor, String unidad, double peso) {
        super(codigo, nombre, marca, precioCompra, stock, estado, proveedor);
        setUnidad(unidad);
        setPeso(peso);
    }

    public String getUnidad() {
        return unidad;
    }

    public void setUnidad(String unidad) {
        if (unidad == null || unidad.isBlank()) {
            throw new IllegalArgumentException("El tipo de unidad no puede estar vacío.");
        }
        String limpio = unidad.trim();
        if (!UNIDADES_VALIDAS.contains(limpio.toLowerCase())) {
            throw new IllegalArgumentException("La unidad debe ser: unidad, metro, kilo o saco.");
        }
        this.unidad = limpio;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        if (peso < 1 || peso > 50) {
            throw new IllegalArgumentException("El peso debe estar entre 1 y 50 kg.");
        }
        this.peso = peso;
    }

    @Override
    public double calcularPrecioVenta() {
        return getPrecioCompra() * RECARGO_VENTA;
    }
}