package com.example.ferreteria.dao;

import com.example.ferreteria.modelo.Producto;

import java.util.List;

/**
 * Operaciones de almacenamiento que utiliza la ventana.
 * <p>
 * Si una operación no puede completarse, debe lanzar PersistenciaException con un
 * mensaje que indique qué operación falló; la ventana muestra ese mensaje en el
 * área de mensajes.
 */
public interface ProductoDAO {

    /**
     * @return todos los productos almacenados, cada uno como objeto de su tipo
     *         (HerElectrica, HerManual o MtConstru), con todos sus datos y su proveedor.
     */
    List<Producto> obtenerTodos() throws PersistenciaException;

    /**
     * Guarda un registro nuevo con todos sus datos, incluidos los propios de su tipo.
     * El identificador lo genera la base de datos.
     */
    void insertar(Producto producto) throws PersistenciaException;

    /**
     * Modifica todos los datos del registro que tiene el mismo código,
     * incluidos los propios de su tipo.
     */
    void actualizar(Producto producto) throws PersistenciaException;

    /**
     * Elimina el registro con el código indicado.
     */
    void eliminar(String codigo) throws PersistenciaException;
}