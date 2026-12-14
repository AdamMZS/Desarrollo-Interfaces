package com.examen.ui;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

import java.util.List;

/**
 * Ventana principal: menú lateral + barra de menús. Cada opción cambia el centro del BorderPane.
 */
public class PrincipalController {

    @FXML
    private BorderPane raiz;
    @FXML
    private Button btnProductos;
    @FXML
    private Button btnEstadisticas;
    @FXML
    private Button btnComponentes;
    @FXML
    private Label lblUsuario;
    @FXML
    private CheckMenuItem menuOscuro;

    @FXML
    private void initialize() {
        Navegador.iniciar(raiz);
        lblUsuario.setText("Sesión: " + Sesion.getUsuario());
        menuOscuro.setSelected(Navegador.isTemaOscuro());
        mostrarProductos();
    }

    @FXML
    private void mostrarProductos() {
        marcar(btnProductos);
        Navegador.mostrar("productos.fxml");
    }

    @FXML
    private void mostrarEstadisticas() {
        marcar(btnEstadisticas);
        Navegador.mostrar("estadisticas.fxml");
    }

    @FXML
    private void mostrarComponentes() {
        marcar(btnComponentes);
        Navegador.mostrar("componentes.fxml");
    }

    @FXML
    private void cambiarTema() {
        Navegador.setTemaOscuro(menuOscuro.isSelected());
    }

    @FXML
    private void cerrarSesion() {
        if (Avisos.confirmar("¿Quieres cerrar la sesión?", "Cerrar sesión")) {
            Sesion.setUsuario(null);
            Navegador.cambiarEscena("login.fxml", "Iniciar sesión");
        }
    }

    @FXML
    private void salir() {
        if (Avisos.confirmar("¿Quieres salir de la aplicación?", "Salir")) {
            Platform.exit();
        }
    }

    @FXML
    private void acercaDe() {
        Avisos.info("Inventario · plantilla de Desarrollo de Interfaces\nJavaFX + FXML · Controller → Service → DAO");
    }

    /** Resalta la opción activa del menú lateral (clase CSS "activo"). */
    private void marcar(Button activo) {
        for (Button b : List.of(btnProductos, btnEstadisticas, btnComponentes)) {
            b.getStyleClass().remove("activo");
        }
        activo.getStyleClass().add("activo");
    }
}
