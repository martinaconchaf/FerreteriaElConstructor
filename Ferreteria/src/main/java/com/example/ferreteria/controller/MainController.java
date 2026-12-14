package com.example.ferreteria.controller;

import com.example.ferreteria.dao.PersistenciaException;
import com.example.ferreteria.dao.ProductoDAO;
import com.example.ferreteria.modelo.EstadoProducto;
import com.example.ferreteria.modelo.HerElectrica;
import com.example.ferreteria.modelo.HerManual;
import com.example.ferreteria.modelo.MtConstru;
import com.example.ferreteria.modelo.Producto;
import com.example.ferreteria.modelo.Proveedor;
import com.example.ferreteria.service.ImpDaoMySql;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseButton;
import javafx.util.StringConverter;

import java.util.List;
import java.util.Locale;

public class MainController {

    private final ProductoDAO dao = new ImpDaoMySql();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private ComboBox<Proveedor> cbProveedor;
    @FXML private ComboBox<EstadoProducto> cbEstado;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtMarca;
    @FXML private TextField txtPrecioCompra;
    @FXML private TextField txtStock;
    @FXML private TextField txtCantidadStock;

    @FXML private TextField txtPotencia;
    @FXML private TextField txtVoltaje;
    @FXML private ComboBox<String> cbFabricacion;
    @FXML private ComboBox<String> cbMango;
    @FXML private ComboBox<String> cbUnidad;
    @FXML private TextField txtPeso;

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Producto> tabla;
    @FXML private TableColumn<Producto, String> colCodigo;
    @FXML private TableColumn<Producto, String> colTipo;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, String> colMarca;
    @FXML private TableColumn<Producto, Integer> colStock;
    @FXML private TableColumn<Producto, String> colEstado;
    @FXML private TableColumn<Producto, String> colProveedor;
    @FXML private TableColumn<Producto, String> colCosto;

    @FXML private Label lblMensaje;

    /** Registro que se está editando; null cuando el formulario registra uno nuevo. */
    private Producto enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(
                HerElectrica.TIPO,
                HerManual.TIPO,
                MtConstru.TIPO
        ));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> {
            actualizarCamposPorTipo();
            if (enEdicion == null) {
                generarCodigoAutomatico();
            }
        });

        if (cbEstado != null) {
            cbEstado.setItems(FXCollections.observableArrayList(EstadoProducto.values()));
        }

        cbFabricacion.setItems(FXCollections.observableArrayList(
                "Acero",
                "Aluminio",
                "Plástico"
        ));
        cbMango.setItems(FXCollections.observableArrayList(
                "Madera",
                "Goma",
                "Plástico"
        ));
        cbUnidad.setItems(FXCollections.observableArrayList(
                "Saco",
                "Unidad",
                "Metro",
                "Caja"
        ));

        configurarComboProveedor();
        cargarProveedores();

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(obtenerTipo(c.getValue())));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colStock.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getStock()));
        if (colEstado != null) {
            colEstado.setCellValueFactory(c -> new SimpleStringProperty(
                    c.getValue().getEstado() != null ? c.getValue().getEstado().getEtiqueta() : ""
            ));
        }
        colProveedor.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getProveedor() != null
                        ? c.getValue().getProveedor().getNombreRazonSocial()
                        : ""
        ));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularPrecioVenta())));

        configurarColoresFilasPorEstado();
        tabla.setPlaceholder(new Label("No hay productos para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        if (!hayDao()) {
            return;
        }
        Producto producto;
        try {
            producto = crearDesdeFormulario();
        } catch (IllegalArgumentException | IllegalAccessException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                dao.insertar(producto);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(producto) + " registrado correctamente.");
            } else {
                dao.actualizar(producto);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(producto) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para editar.");
            return;
        }
        enEdicion = seleccionado;
        cbTipo.setValue(obtenerTipo(seleccionado));
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionado.getCodigo());
        txtCodigo.setDisable(true);
        txtNombre.setText(seleccionado.getNombre());
        txtMarca.setText(seleccionado.getMarca());
        txtPrecioCompra.setText(String.valueOf(seleccionado.getPrecioCompra()));
        txtStock.setText(String.valueOf(seleccionado.getStock()));
        if (cbEstado != null) {
            cbEstado.setDisable(false);
            cbEstado.setValue(seleccionado.getEstado());
        }
        cbProveedor.setValue(seleccionado.getProveedor());

        if (seleccionado instanceof HerElectrica he) {
            txtPotencia.setText(String.valueOf(he.getPotencia()));
            txtVoltaje.setText(String.valueOf(he.getVoltaje()));
        } else if (seleccionado instanceof HerManual hm) {
            cbFabricacion.setValue(hm.getFabricacion());
            cbMango.setValue(hm.getMango());
        } else if (seleccionado instanceof MtConstru mc) {
            cbUnidad.setValue(mc.getUnidad());
            txtPeso.setText(String.valueOf(mc.getPeso()));
        }

        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtNombre.requestFocus();
        mostrarInfo("Editando " + describir(seleccionado)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        if (!hayDao()) {
            return;
        }
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionado.getCodigo());
            if (enEdicion != null && enEdicion.getCodigo().equals(seleccionado.getCodigo())) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onAumentarStock() {
        ajustarStockSeleccionado(true);
    }

    @FXML
    private void onDisminuirStock() {
        ajustarStockSeleccionado(false);
    }

    // ---------------------------------------------------------------- apoyo

    private void generarCodigoAutomatico() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            txtCodigo.clear();
            return;
        }

        String prefijo = obtenerPrefijoTipo(tipo);
        int maxCorrelativo = 0;

        if (dao != null) {
            try {
                for (Producto p : dao.obtenerTodos()) {
                    String cod = p.getCodigo();
                    if (cod != null && cod.startsWith(prefijo + "-")) {
                        String parteNum = cod.substring((prefijo + "-").length());
                        if (parteNum.matches("\\d{4}")) {
                            int num = Integer.parseInt(parteNum);
                            if (num > maxCorrelativo) {
                                maxCorrelativo = num;
                            }
                        }
                    }
                }
            } catch (PersistenciaException e) {
                mostrarError("No se pudo calcular el correlativo automático: " + e.getMessage());
            }
        }

        int siguiente = maxCorrelativo + 1;
        txtCodigo.setText(String.format("%s-%04d", prefijo, siguiente));
    }

    private String obtenerPrefijoTipo(String tipo) {
        if (HerElectrica.TIPO.equals(tipo)) {
            return "FER-HEE";
        } else if (HerManual.TIPO.equals(tipo)) {
            return "FER-HMA";
        }
        return "FER-MCO";
    }

    private void ajustarStockSeleccionado(boolean aumentar) {
        if (!hayDao()) {
            return;
        }
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para ajustar su stock.");
            return;
        }
        if (txtCantidadStock == null || txtCantidadStock.getText().isBlank()) {
            mostrarError("Ingresa una cantidad entera mayor que cero.");
            return;
        }

        int cantidad;
        try {
            cantidad = leerEntero(txtCantidadStock.getText(), "Cantidad: debe ser un número entero.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (aumentar) {
                seleccionado.aumentarStock(cantidad);
            } else {
                seleccionado.disminuirStock(cantidad);
            }
            dao.actualizar(seleccionado);
            cargarTabla();
            if (enEdicion != null && enEdicion.getCodigo().equals(seleccionado.getCodigo())) {
                enEdicion = seleccionado;
                txtStock.setText(String.valueOf(seleccionado.getStock()));
            }
            txtCantidadStock.clear();
            mostrarExito("Stock actualizado para " + describir(seleccionado)
                    + ": nuevo stock = " + seleccionado.getStock() + ".");
        } catch (IllegalAccessException | IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error al guardar el nuevo stock: " + e.getMessage());
        }
    }

    private void configurarColoresFilasPorEstado() {
        String css = "data:text/css,"
                + ".fila-seleccionada .table-cell { -fx-text-fill: #ffffff; }"
                + ".fila-normal .table-cell { -fx-text-fill: #111827; }";
        if (!tabla.getStylesheets().contains(css)) {
            tabla.getStylesheets().add(css);
        }

        tabla.setRowFactory(tv -> new TableRow<>() {
            private boolean estabaSeleccionadaAlPresionar;

            {
                setOnMousePressed(event -> {
                    if (event.getButton() == MouseButton.PRIMARY && !isEmpty()) {
                        estabaSeleccionadaAlPresionar = isSelected();
                    } else {
                        estabaSeleccionadaAlPresionar = false;
                    }
                });

                setOnMouseClicked(event -> {
                    if (event.getButton() == MouseButton.PRIMARY && !isEmpty()) {
                        if (estabaSeleccionadaAlPresionar && isSelected()) {
                            tv.getSelectionModel().clearSelection(getIndex());
                            event.consume();
                        }
                    }
                    estabaSeleccionadaAlPresionar = false;
                });

                selectedProperty().addListener((obs, oldVal, newVal) -> aplicarEstiloFila(getItem(), isEmpty()));
                itemProperty().addListener((obs, oldItem, newItem) -> aplicarEstiloFila(newItem, isEmpty()));
                emptyProperty().addListener((obs, wasEmpty, isNowEmpty) -> aplicarEstiloFila(getItem(), isNowEmpty));
            }

            @Override
            protected void updateItem(Producto item, boolean empty) {
                super.updateItem(item, empty);
                aplicarEstiloFila(item, empty);
            }

            private void aplicarEstiloFila(Producto item, boolean empty) {
                getStyleClass().removeAll("fila-seleccionada", "fila-normal");

                if (empty || item == null || item.getEstado() == null) {
                    setStyle("");
                    return;
                }

                if (isSelected()) {
                    getStyleClass().add("fila-seleccionada");
                    setStyle("-fx-background-color: #1d4ed8;");
                    return;
                }

                getStyleClass().add("fila-normal");
                switch (item.getEstado()) {
                    case REGISTRADO -> setStyle("-fx-background-color: #e5e7eb;");
                    case DISPONIBLE -> setStyle("-fx-background-color: #dcfce7;");
                    case SUSPENDIDO -> setStyle("-fx-background-color: #fef9c3;");
                    case DESCONTINUADO -> setStyle("-fx-background-color: #fee2e2;");
                }
            }
        });
    }

    private void configurarComboProveedor() {
        cbProveedor.setConverter(new StringConverter<>() {
            @Override
            public String toString(Proveedor p) {
                if (p == null) {
                    return "";
                }
                return p.getNombreRazonSocial() + " (" + p.getNumRut() + "-" + p.getDvRut() + ")";
            }

            @Override
            public Proveedor fromString(String string) {
                return null;
            }
        });
    }

    private void cargarProveedores() {
        if (!hayDao()) {
            return;
        }
        try {
            List<Proveedor> proveedores = listarProveedores();
            cbProveedor.setItems(FXCollections.observableArrayList(proveedores));
        } catch (PersistenciaException e) {
            mostrarError("Error al cargar proveedores: " + e.getMessage());
        }
    }

    private List<Proveedor> listarProveedores() throws PersistenciaException {
        try {
            String sql = "SELECT num_rut, dv_rut, nombre_razon_social, telefono, correo, direccion FROM proveedor ORDER BY id";
            List<Proveedor> lista = new java.util.ArrayList<>();
            try (var con = com.example.ferreteria.conexion.ConexionBD.getConnection();
                 var ps = con.prepareStatement(sql);
                 var rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Proveedor(
                            rs.getInt("num_rut"),
                            rs.getString("dv_rut").charAt(0),
                            rs.getString("nombre_razon_social"),
                            rs.getInt("telefono"),
                            rs.getString("correo"),
                            rs.getString("direccion")
                    ));
                }
            }
            return lista;
        } catch (java.sql.SQLException ex) {
            throw new PersistenciaException("Error al listar proveedores: " + ex.getMessage());
        }
    }

    private void cargarTabla() {
        if (!hayDao()) {
            tabla.getItems().clear();
            return;
        }
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private boolean hayDao() {
        if (dao == null) {
            mostrarError("Aún no hay una implementación de ProductoDAO asignada en MainController.");
            return false;
        }
        return true;
    }

    private Producto crearDesdeFormulario() throws IllegalAccessException {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de producto.");
        }
        Proveedor proveedor = cbProveedor.getValue();
        if (proveedor == null) {
            throw new IllegalArgumentException("Selecciona un proveedor.");
        }

        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText();
        String marca = txtMarca.getText();
        double precioCompra = leerDecimal(txtPrecioCompra.getText(), "Precio compra: debe ser un número.");
        int stock = leerEntero(txtStock.getText(), "Stock: debe ser un número entero.");

        EstadoProducto estado = (enEdicion == null)
                ? EstadoProducto.REGISTRADO
                : (cbEstado != null && cbEstado.getValue() != null ? cbEstado.getValue() : enEdicion.getEstado());

        if (HerElectrica.TIPO.equals(tipo)) {
            int potencia = leerEntero(txtPotencia.getText(), "Potencia: debe ser un número entero.");
            int voltaje = leerEntero(txtVoltaje.getText(), "Voltaje: debe ser un número entero.");
            return new HerElectrica(codigo, nombre, marca, precioCompra, stock, estado, proveedor, potencia, voltaje);
        } else if (HerManual.TIPO.equals(tipo)) {
            String fabricacion = cbFabricacion.getValue();
            String mango = cbMango.getValue();
            if (fabricacion == null || fabricacion.isBlank()) {
                throw new IllegalArgumentException("Selecciona la fabricación.");
            }
            if (mango == null || mango.isBlank()) {
                throw new IllegalArgumentException("Selecciona el mango.");
            }
            return new HerManual(codigo, nombre, marca, precioCompra, stock, estado, proveedor, fabricacion, mango);
        }
        String unidad = cbUnidad.getValue();
        if (unidad == null || unidad.isBlank()) {
            throw new IllegalArgumentException("Selecciona la unidad.");
        }
        double peso = leerDecimal(txtPeso.getText(), "Peso: debe ser un número.");
        return new MtConstru(codigo, nombre, marca, precioCompra, stock, estado, proveedor, unidad, peso);
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esElectrica = HerElectrica.TIPO.equals(cbTipo.getValue());
        boolean esManual = HerManual.TIPO.equals(cbTipo.getValue());
        boolean esConstru = MtConstru.TIPO.equals(cbTipo.getValue());

        txtCodigo.setDisable(enEdicion != null || cbTipo.getValue() != null);

        txtPotencia.setDisable(!esElectrica);
        txtVoltaje.setDisable(!esElectrica);

        cbFabricacion.setDisable(!esManual);
        cbMango.setDisable(!esManual);

        cbUnidad.setDisable(!esConstru);
        txtPeso.setDisable(!esConstru);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        cbProveedor.setValue(null);
        if (cbEstado != null) {
            cbEstado.setValue(EstadoProducto.REGISTRADO);
            cbEstado.setDisable(true);
        }
        txtCodigo.setDisable(false);
        txtCodigo.clear();
        txtNombre.clear();
        txtMarca.clear();
        txtPrecioCompra.clear();
        txtStock.clear();
        if (txtCantidadStock != null) {
            txtCantidadStock.clear();
        }
        txtPotencia.clear();
        txtVoltaje.clear();
        cbFabricacion.setValue(null);
        cbMango.setValue(null);
        cbUnidad.setValue(null);
        txtPeso.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String obtenerTipo(Producto producto) {
        if (producto instanceof HerElectrica) {
            return HerElectrica.TIPO;
        } else if (producto instanceof HerManual) {
            return HerManual.TIPO;
        }
        return MtConstru.TIPO;
    }

    private String describir(Producto registro) {
        return registro.getCodigo() + " (" + obtenerTipo(registro) + ")";
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}