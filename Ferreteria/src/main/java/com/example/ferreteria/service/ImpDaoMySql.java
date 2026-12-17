package com.example.ferreteria.service;

import com.example.ferreteria.conexion.ConexionBD;
import com.example.ferreteria.dao.PersistenciaException;
import com.example.ferreteria.dao.ProductoDAO;
import com.example.ferreteria.modelo.EstadoProducto;
import com.example.ferreteria.modelo.HerElectrica;
import com.example.ferreteria.modelo.HerManual;
import com.example.ferreteria.modelo.MtConstru;
import com.example.ferreteria.modelo.Producto;
import com.example.ferreteria.modelo.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ImpDaoMySql implements ProductoDAO {

    private static final int LIMITE_POR_PROVEEDOR = 10;
    private static final int CAPACIDAD_ELECTRICAS = 15;
    private static final int CAPACIDAD_MANUALES = 20;
    private static final int CAPACIDAD_CONSTRUCCION = 25;

    @Override
    public List<Producto> obtenerTodos() throws PersistenciaException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT p.id_tipo, p.codigo, p.nombre, p.marca, p.precio_compra, p.stock, p.estado, "
                + "p.potencia, p.voltaje, p.fabricacion, p.mango, p.unidad, p.peso, "
                + "pr.num_rut, pr.dv_rut, pr.nombre_razon_social, pr.telefono, pr.correo, pr.direccion "
                + "FROM producto p "
                + "INNER JOIN proveedor pr ON p.id_proveedor = pr.id "
                + "ORDER BY p.id";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int idTipo = rs.getInt("id_tipo");
                String codigo = rs.getString("codigo");
                String nombre = rs.getString("nombre");
                String marca = rs.getString("marca");
                double precioCompra = rs.getDouble("precio_compra");
                int stock = rs.getInt("stock");
                EstadoProducto estado = EstadoProducto.valueOf(rs.getString("estado").trim().toUpperCase());

                Proveedor proveedor = new Proveedor(
                        rs.getInt("num_rut"),
                        rs.getString("dv_rut").charAt(0),
                        rs.getString("nombre_razon_social"),
                        rs.getInt("telefono"),
                        rs.getString("correo"),
                        rs.getString("direccion")
                );

                Producto producto;
                if (idTipo == 1) {
                    int potencia = rs.getInt("potencia");
                    int voltaje = rs.getInt("voltaje");
                    producto = new HerElectrica(codigo, nombre, marca, precioCompra, stock, estado, proveedor, potencia, voltaje);
                } else if (idTipo == 2) {
                    String fabricacion = rs.getString("fabricacion");
                    String mango = rs.getString("mango");
                    producto = new HerManual(codigo, nombre, marca, precioCompra, stock, estado, proveedor, fabricacion, mango);
                } else {
                    String unidad = rs.getString("unidad");
                    double peso = rs.getDouble("peso");
                    producto = new MtConstru(codigo, nombre, marca, precioCompra, stock, estado, proveedor, unidad, peso);
                }

                lista.add(producto);
            }
        } catch (SQLException | IllegalAccessException ex) {
            throw new PersistenciaException("Error al listar producto: " + ex.getMessage());
        }
        return lista;
    }

    @Override
    public void insertar(Producto producto) throws PersistenciaException {
        if (producto == null) {
            throw new PersistenciaException("Error al insertar: el producto no puede ser nulo.");
        }

        int idProveedor = obtenerIdProveedor(producto.getProveedor());
        int idTipo = obtenerIdTipo(producto);

        validarLimiteProveedor(idProveedor);
        if (producto.getEstado() != EstadoProducto.DESCONTINUADO) {
            validarCapacidadPorTipo(idTipo, null);
        }

        if (producto instanceof HerElectrica) {
            String sql = "INSERT INTO producto (codigo, nombre, marca, precio_compra, stock, estado, id_proveedor, potencia, voltaje, id_tipo) VALUES (?,?,?,?,?,?,?,?,?,?)";
            try (Connection con = ConexionBD.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, producto.getCodigo());
                ps.setString(2, producto.getNombre());
                ps.setString(3, producto.getMarca());
                ps.setDouble(4, producto.getPrecioCompra());
                ps.setInt(5, producto.getStock());
                ps.setString(6, producto.getEstado().name());
                ps.setInt(7, idProveedor);
                ps.setInt(8, ((HerElectrica) producto).getPotencia());
                ps.setInt(9, ((HerElectrica) producto).getVoltaje());
                ps.setInt(10, 1);

                ps.executeUpdate();
            } catch (SQLException ex) {
                throw new PersistenciaException("Error al insertar: " + ex.getMessage());
            }
        } else if (producto instanceof HerManual) {
            String sql = "INSERT INTO producto (codigo, nombre, marca, precio_compra, stock, estado, id_proveedor, fabricacion, mango, id_tipo) VALUES (?,?,?,?,?,?,?,?,?,?)";
            try (Connection con = ConexionBD.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, producto.getCodigo());
                ps.setString(2, producto.getNombre());
                ps.setString(3, producto.getMarca());
                ps.setDouble(4, producto.getPrecioCompra());
                ps.setInt(5, producto.getStock());
                ps.setString(6, producto.getEstado().name());
                ps.setInt(7, idProveedor);
                ps.setString(8, ((HerManual) producto).getFabricacion());
                ps.setString(9, ((HerManual) producto).getMango());
                ps.setInt(10, 2);

                ps.executeUpdate();
            } catch (SQLException ex) {
                throw new PersistenciaException("Error al insertar: " + ex.getMessage());
            }
        } else {
            String sql = "INSERT INTO producto (codigo, nombre, marca, precio_compra, stock, estado, id_proveedor, unidad, peso, id_tipo) VALUES (?,?,?,?,?,?,?,?,?,?)";
            try (Connection con = ConexionBD.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, producto.getCodigo());
                ps.setString(2, producto.getNombre());
                ps.setString(3, producto.getMarca());
                ps.setDouble(4, producto.getPrecioCompra());
                ps.setInt(5, producto.getStock());
                ps.setString(6, producto.getEstado().name());
                ps.setInt(7, idProveedor);
                ps.setString(8, ((MtConstru) producto).getUnidad());
                ps.setDouble(9, ((MtConstru) producto).getPeso());
                ps.setInt(10, 3);

                ps.executeUpdate();
            } catch (SQLException ex) {
                throw new PersistenciaException("Error al insertar: " + ex.getMessage());
            }
        }
    }

    @Override
    public void actualizar(Producto producto) throws PersistenciaException {
        if (producto == null) {
            throw new PersistenciaException("Error al actualizar: el producto no puede ser nulo.");
        }

        int idProveedor = obtenerIdProveedor(producto.getProveedor());
        int idTipo = obtenerIdTipo(producto);

        if (producto.getEstado() != EstadoProducto.DESCONTINUADO) {
            validarCapacidadPorTipo(idTipo, producto.getCodigo());
        }

        if (producto instanceof HerElectrica) {
            String sql = "UPDATE producto SET nombre = ?, marca = ?, precio_compra = ?, stock = ?, estado = ?, id_proveedor = ?, potencia = ?, voltaje = ? WHERE codigo = ?";
            try (Connection con = ConexionBD.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, producto.getNombre());
                ps.setString(2, producto.getMarca());
                ps.setDouble(3, producto.getPrecioCompra());
                ps.setInt(4, producto.getStock());
                ps.setString(5, producto.getEstado().name());
                ps.setInt(6, idProveedor);
                ps.setInt(7, ((HerElectrica) producto).getPotencia());
                ps.setInt(8, ((HerElectrica) producto).getVoltaje());
                ps.setString(9, producto.getCodigo());

                ps.executeUpdate();
            } catch (SQLException ex) {
                throw new PersistenciaException("Error al actualizar: " + ex.getMessage());
            }
        } else if (producto instanceof HerManual) {
            String sql = "UPDATE producto SET nombre = ?, marca = ?, precio_compra = ?, stock = ?, estado = ?, id_proveedor = ?, fabricacion = ?, mango = ? WHERE codigo = ?";
            try (Connection con = ConexionBD.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, producto.getNombre());
                ps.setString(2, producto.getMarca());
                ps.setDouble(3, producto.getPrecioCompra());
                ps.setInt(4, producto.getStock());
                ps.setString(5, producto.getEstado().name());
                ps.setInt(6, idProveedor);
                ps.setString(7, ((HerManual) producto).getFabricacion());
                ps.setString(8, ((HerManual) producto).getMango());
                ps.setString(9, producto.getCodigo());

                ps.executeUpdate();
            } catch (SQLException ex) {
                throw new PersistenciaException("Error al actualizar: " + ex.getMessage());
            }
        } else {
            String sql = "UPDATE producto SET nombre = ?, marca = ?, precio_compra = ?, stock = ?, estado = ?, id_proveedor = ?, unidad = ?, peso = ? WHERE codigo = ?";
            try (Connection con = ConexionBD.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, producto.getNombre());
                ps.setString(2, producto.getMarca());
                ps.setDouble(3, producto.getPrecioCompra());
                ps.setInt(4, producto.getStock());
                ps.setString(5, producto.getEstado().name());
                ps.setInt(6, idProveedor);
                ps.setString(7, ((MtConstru) producto).getUnidad());
                ps.setDouble(8, ((MtConstru) producto).getPeso());
                ps.setString(9, producto.getCodigo());

                ps.executeUpdate();
            } catch (SQLException ex) {
                throw new PersistenciaException("Error al actualizar: " + ex.getMessage());
            }
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM producto WHERE codigo = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al eliminar: " + ex.getMessage());
        }
    }

    private void validarLimiteProveedor(int idProveedor) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM producto WHERE id_proveedor = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProveedor);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) >= LIMITE_POR_PROVEEDOR) {
                    throw new PersistenciaException("Error al insertar: el proveedor alcanzó su límite máximo de " + LIMITE_POR_PROVEEDOR + " productos.");
                }
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al validar límite de proveedor: " + ex.getMessage());
        }
    }

    private void validarCapacidadPorTipo(int idTipo, String codigoExcluir) throws PersistenciaException {
        int limite = obtenerCapacidadMaxima(idTipo);
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM producto WHERE id_tipo = ? AND estado <> 'DESCONTINUADO'");
        if (codigoExcluir != null) {
            sql.append(" AND codigo <> ?");
        }

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            ps.setInt(1, idTipo);
            if (codigoExcluir != null) {
                ps.setString(2, codigoExcluir);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) >= limite) {
                    throw new PersistenciaException("Error de capacidad: se alcanzó el máximo de " + limite + " productos activos (no descontinuados) para este tipo.");
                }
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al validar capacidad por tipo: " + ex.getMessage());
        }
    }

    private int obtenerCapacidadMaxima(int idTipo) throws PersistenciaException {
        return switch (idTipo) {
            case 1 -> CAPACIDAD_ELECTRICAS;
            case 2 -> CAPACIDAD_MANUALES;
            case 3 -> CAPACIDAD_CONSTRUCCION;
            default -> throw new PersistenciaException("Tipo de producto no válido: " + idTipo);
        };
    }

    private int obtenerIdTipo(Producto producto) throws PersistenciaException {
        if (producto instanceof HerElectrica) {
            return 1;
        } else if (producto instanceof HerManual) {
            return 2;
        } else if (producto instanceof MtConstru) {
            return 3;
        }
        throw new PersistenciaException("Tipo de producto no soportado: " + producto.getClass().getSimpleName());
    }

    private int obtenerIdProveedor(Proveedor proveedor) throws PersistenciaException {
        if (proveedor == null) {
            throw new PersistenciaException("Error al obtener proveedor: el producto no tiene proveedor.");
        }

        String sql = "SELECT id FROM proveedor WHERE num_rut = ? AND dv_rut = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, proveedor.getNumRut());
            ps.setString(2, String.valueOf(proveedor.getDvRut()));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
                throw new PersistenciaException("Error al obtener proveedor: no existe RUT " + proveedor.getNumRut() + "-" + proveedor.getDvRut());
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al consultar proveedor: " + ex.getMessage());
        }
    }
}