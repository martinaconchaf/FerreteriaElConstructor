package com.example.ferreteria.modelo;

import java.util.Objects;

public class Proveedor {

    private int numRut;
    private char dvRut;
    private String nombreRazonSocial;
    private int telefono;
    private String correo;
    private String direccion;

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
        if (numRut < 1000000 || numRut > 99999999) {
            throw new IllegalArgumentException("El número de RUT debe estar entre 1.000.000 y 99.999.999.");
        }
        this.numRut = numRut;
    }

    public char getDvRut() {
        return dvRut;
    }

    public void setDvRut(char dvRut) {
        char dv = Character.toUpperCase(dvRut);
        if (!Character.isDigit(dv) && dv != 'K') {
            throw new IllegalArgumentException("El dígito verificador debe ser un número o 'K'.");
        }
        this.dvRut = dv;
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
        if (telefono < 100000000 || telefono > 999999999) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos (ej. 987654321).");
        }
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.isBlank() || !correo.contains("@")) {
            throw new IllegalArgumentException("Ingresa un correo electrónico válido.");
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Proveedor that)) {
            return false;
        }
        return numRut == that.numRut && dvRut == that.dvRut;
    }

    @Override
    public int hashCode() {
        return Objects.hash(numRut, dvRut);
    }

    @Override
    public String toString() {
        return nombreRazonSocial + " (" + numRut + "-" + dvRut + ")";
    }
}