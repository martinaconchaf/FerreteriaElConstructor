package com.example.ferreteria.modelo;

public class MtConstru extends Producto{

    public static final String TIPO = "Material de construcción";
    private static final double COSTO_BASE = 5000;
    private static final double RECARGO = 0.20;

    private String unidad;
    private double peso;


    public MtConstru(String codigo, String nombre, String marca, double precioCompra, int stock, boolean estado, Proveedor proveedor, String unidad, Double peso) {
        super(codigo, nombre, marca, precioCompra, stock, estado, proveedor);
        setUnidad(unidad);
        setPeso(peso);
    }

    public String getUnidad() {return unidad;}

    public void setUnidad(String unidad) {
        if (unidad == null || unidad.isBlank()) {
            throw new IllegalArgumentException("El tipo de unidad no puede estar vacío.");
        }
        this.unidad = unidad;
    }

    public Double getPeso() {return peso;}

    public void setPeso(Double peso) {
        if (peso < 0 || peso > 50) {
            throw new IllegalArgumentException("El stock debe estar en el rango entre 0 y 50kg.");
        }
        this.peso = peso;
    }

    @Override
    public double calcularCostoProducto() {
        double costo = COSTO_BASE;
        costo += COSTO_BASE * RECARGO;
        return costo;
    }
}
