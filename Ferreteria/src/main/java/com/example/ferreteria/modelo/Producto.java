package com.example.ferreteria.modelo;

import java.util.regex.Pattern;

public abstract class Producto implements IInventariable {

    private static final Pattern PATRON_CODIGO = Pattern.compile("^FER-[A-Z]{3}-\\d{4}$");

    private String codigo;
    private String nombre;
    private String marca;
    private double precioCompra;
    private int stock;
    private EstadoProducto estado;
    private Proveedor proveedor;

    protected Producto() {
    }

    /**
     * Constructor para productos nuevos: inicia siempre en estado Registrado.
     */
    public Producto(String codigo, String nombre, String marca, double precioCompra, int stock, Proveedor proveedor) {
        this(codigo, nombre, marca, precioCompra, stock, EstadoProducto.REGISTRADO, proveedor);
    }

    /**
     * Constructor completo (útil al reconstruir desde la base de datos o editar).
     */
    public Producto(String codigo, String nombre, String marca, double precioCompra, int stock, EstadoProducto estado, Proveedor proveedor) {
        setCodigo(codigo);
        setNombre(nombre);
        setMarca(marca);
        setPrecioCompra(precioCompra);
        setStock(stock);
        setEstado(estado);
        setProveedor(proveedor);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        String limpio = codigo.trim().toUpperCase();
        if (!PATRON_CODIGO.matcher(limpio).matches()) {
            throw new IllegalArgumentException("El código debe tener el formato FER-TTT-0000 (ej. FER-HEE-0001).");
        }
        this.codigo = limpio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }
        this.marca = marca.trim();
    }

    public double getPrecioCompra() {
        return precioCompra;
    }

    public void setPrecioCompra(double precioCompra) {
        if (precioCompra <= 0) {
            throw new IllegalArgumentException("El precio de compra debe ser mayor que cero.");
        }
        this.precioCompra = precioCompra;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0 || stock > 10000) {
            throw new IllegalArgumentException("El stock debe estar en el rango entre 0 y 10000.");
        }
        this.stock = stock;
    }

    public EstadoProducto getEstado() {
        return estado;
    }

    public void setEstado(EstadoProducto estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        this.estado = estado;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        if (proveedor == null) {
            throw new NullPointerException("El producto debe tener un proveedor asociado.");
        }
        this.proveedor = proveedor;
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

    public abstract double calcularPrecioVenta();

    public int validarCantidadPositiva(int cantidad) throws IllegalAccessException {
        if (cantidad <= 0) {
            throw new IllegalAccessException("La cantidad no puede ser menor a 0");
        }
        return cantidad;
    }

    @Override
    public void aumentarStock(int cantidad) throws IllegalAccessException {
        validarCantidadPositiva(cantidad);
        setStock(this.stock + cantidad);
    }

    @Override
    public void disminuirStock(int cantidad) throws IllegalAccessException {
        validarCantidadPositiva(cantidad);
        if (!hayStockSuficiente(cantidad)) {
            throw new IllegalArgumentException("Stock insuficiente para disminuir");
        }
        this.stock -= cantidad;
    }

    @Override
    public boolean hayStockSuficiente(int cantidad) throws IllegalAccessException {
        validarCantidadPositiva(cantidad);
        return this.stock >= cantidad;
    }
}