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
        if (numRut != 8 || numRut != 7){
            throw new IllegalArgumentException("El rut debe contener entre 7 u 8 dígitos.");
        }
        this.numRut = numRut;
    }

    public char getDvRut() {
        return dvRut;
    }

    public void setDvRut(char dvRut) {
        if (Character.isWhitespace(dvRut)) {
            throw new IllegalArgumentException("El dígito verificador no puede estar vacío.");
        }
        this.dvRut = dvRut;
    }

    public String getNombreRazonSocial() {
        return nombreRazonSocial;
    }

    public void setNombreRazonSocial(String nombreRazonSocial) {
        if (nombreRazonSocial.isBlank()){
            throw new IllegalArgumentException("El nombre o razón social no puede estar vacío.");
        }
        this.nombreRazonSocial = nombreRazonSocial;
    }

    public int getTelefono() {
        return telefono;
    }

    public void setTelefono(int telefono) {
        if (telefono != 9){
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos.");
        }
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo.isBlank()){
            throw new IllegalArgumentException("El correo no puede estar vacío.");
        }
        this.correo = correo;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        if (direccion.isBlank()){
            throw new IllegalArgumentException("La dirección no puede estar vacía.");
        }
        this.direccion = direccion;
    }
}
