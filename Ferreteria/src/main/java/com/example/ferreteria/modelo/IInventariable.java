package com.example.ferreteria.modelo;

public interface IInventariable {

    void aumentarStock(int cantidad);

    void disminuirStock(int cantidad);

    boolean hayStockSuficiente(int cantidad);

}
