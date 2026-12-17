package com.example.ferreteria.modelo;

public interface IInventariable {

    void aumentarStock(int cantidad) throws IllegalAccessException;

    void disminuirStock(int cantidad) throws IllegalAccessException;

    boolean hayStockSuficiente(int cantidad) throws IllegalAccessException;
}