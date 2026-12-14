package com.example.ferreteria.modelo;

public class Proveedor {
    private int numRut;
    private char dvRut;
    private String nombreRazonSocial;
    private int telefono;
    private String correo;
    private String direccion;

    public Proveedor() {
    }

    public Proveedor(int numRut, char dvRut, String nombreRazonSocial, int telefono, String correo, String direccion) {
        setNumRut(numRut);
        setDvRut(dvRut);
        setNombreRazonSocial(nombreRazonSocial);
        setTelefono(telefono);
        setCorreo(correo);
        setDireccion(direccion);
    }

    public int getNumRut() {
        return numRut;
    }

    public void setNumRut(int numRut) {
        if (numRut < 1_000_000 || numRut > 99_999_999) {
            throw new IllegalArgumentException("El RUT debe contener entre 7 y 8 dígitos.");
        }
        this.numRut = numRut;
    }

    public char getDvRut() {
        return dvRut;
    }

    public void setDvRut(char dvRut) {
        char dvUpper = Character.toUpperCase(dvRut);
        if (Character.isWhitespace(dvUpper) || (!Character.isDigit(dvUpper) && dvUpper != 'K')) {
            throw new IllegalArgumentException("El dígito verificador debe ser un número o 'K'.");
        }
        this.dvRut = dvUpper;
    }

    public String getNombreRazonSocial() {
        return nombreRazonSocial;
    }

    public void setNombreRazonSocial(String nombreRazonSocial) {
        if (nombreRazonSocial == null || nombreRazonSocial.isBlank()) {
            throw new IllegalArgumentException("El nombre o razón social no puede estar vacío.");
        }
        this.nombreRazonSocial = nombreRazonSocial.trim();
    }

    public int getTelefono() {
        return telefono;
    }

    public void setTelefono(int telefono) {
        if (telefono < 100_000_000 || telefono > 999_999_999) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos.");
        }
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("El correo no puede estar vacío.");
        }
        this.correo = correo.trim();
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        if (direccion == null || direccion.isBlank()) {
            throw new IllegalArgumentException("La dirección no puede estar vacía.");
        }
        this.direccion = direccion.trim();
    }
}