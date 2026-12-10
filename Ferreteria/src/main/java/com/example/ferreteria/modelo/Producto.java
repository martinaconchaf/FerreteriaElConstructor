package com.example.ferreteria.modelo;

public abstract class Producto {

    private String codigo;
    private String nombre;
    private String marca;
    private double precioCompra;
    private int stock;
    private boolean estado;

    protected Producto() {
    }

    protected Producto(String codigo, String nombre, String marca, double precioCompra, int stock, boolean estado) {
        setCodigo(codigo);
        setNombre(nombre);
        setMarca(marca);
        setPrecioCompra(precioCompra);
        setStock(stock);
        setEstado(estado);
    }

    public String getCodigo() {return codigo;}

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        this.codigo = codigo.trim();
    }

    public String getNombre() {return nombre;}

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getMarca() {return marca;}

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }
        this.marca = marca.trim();
    }

    public double getPrecioCompra() {return precioCompra;}

    public void setPrecioCompra(double precioCompra){
        if (precioCompra <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero.");
        }
        this.precioCompra = precioCompra;
    }

    public int getStock() {return stock;}

    public void setStock(int stock) {
        if (stock < 0 || stock > 10000) {
            throw new IllegalArgumentException("El stock debe estar en el rango entre 0 y 10000.");
        }
        this.stock = stock;
    }

    public boolean isEstado() {return estado;}

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "Producto{" +
                "codigo='" + codigo + '\'' +
                ", nombre='" + nombre + '\'' +
                ", marca='" + marca + '\'' +
                ", precioCompra=" + precioCompra +
                ", stock=" + stock +
                ", estado=" + estado +
                '}';
    }

    public abstract double calcularCostoProducto();
}
