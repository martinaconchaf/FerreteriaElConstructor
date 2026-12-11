package com.example.ferreteria.modelo;

public interface IInventariable {

    int aumentarStock();

    void setAumentarStock(int aumentarStock);

    int disminuirStock();

    void setDisminuirStock(int disminuirStock);

    int hayStockSuficiente();

    void setHayStockSuficiente(int hayStockSuficiente);

}
