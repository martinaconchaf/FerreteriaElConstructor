package com.example.ferreteria.modelo;

public enum EstadoProducto {
    REGISTRADO("Registrado"),
    DISPONIBLE("Disponible"),
    SUSPENDIDO("Suspendido"),
    DESCONTINUADO("Descontinuado");

    private final String etiqueta;

    EstadoProducto(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}