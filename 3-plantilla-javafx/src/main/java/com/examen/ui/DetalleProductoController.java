package com.examen.ui;

import com.examen.model.Producto;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Detalle de un producto. No tiene datos hasta que ProductosController llama a mostrar(id):
 * por eso se rellena en mostrar() y no en initialize().
 */
public class DetalleProductoController {

    @FXML
    private Label lblNombre;
    @FXML
    private Label lblSubtitulo;
    @FXML
    private Label lblCategoria;
    @FXML
    private Label lblPrecio;
    @FXML
    private Label lblStock;
    @FXML
    private Label lblFecha;
    @FXML
    private Label lblDisponible;
    @FXML
    private Label lblDescripcion;

    private Producto producto;

    public void mostrar(int id) {
        try {
            producto = Servicios.productos().ver(id);
        } catch (RuntimeException e) {
            Avisos.error(Avisos.causa(e));
            volver();
            return;
        }
        lblNombre.setText(producto.getNombre());
        lblSubtitulo.setText("Producto #" + producto.getId());
        lblCategoria.setText(producto.getCategoria().toString());
        lblCategoria.getStyleClass().removeIf(clase -> clase.startsWith("categoria-"));
        lblCategoria.getStyleClass().add("categoria-" + producto.getCategoria().name());
        lblPrecio.setText(Campos.precio(producto.getPrecio()));
        lblStock.setText(producto.getStock() + " unidades");
        lblFecha.setText(Campos.fecha(producto.getFechaAlta()));
        lblDisponible.setText(producto.isDisponible() ? "Sí" : "No");
        lblDescripcion.setText(Campos.texto(producto.getDescripcion()));
    }

    @FXML
    private void volver() {
        Navegador.mostrar("productos.fxml");
    }

    @FXML
    private void editar() {
        FormularioProductoController formulario = Navegador.abrirDialogo(
                "formulario-producto.fxml", "Editar producto", f -> f.editar(producto));
        if (formulario.isGuardado()) {
            mostrar(producto.getId());
        }
    }

    @FXML
    private void borrar() {
        if (Avisos.confirmar("¿Borrar «" + producto.getNombre() + "»?\nNo se puede deshacer.", "Borrar")) {
            try {
                Servicios.productos().borrar(producto.getId());
                volver();
            } catch (RuntimeException e) {
                Avisos.error(Avisos.causa(e));
            }
        }
    }
}
