package com.examen.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Pantalla de login. Si es correcto, guarda el usuario en Sesion y cambia a la pantalla principal. */
public class LoginController {

    @FXML
    private TextField txtUsuario;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private Label lblError;
    @FXML
    private Button btnEntrar;

    /**
     * Se ejecuta DESPUÉS de cargar el FXML (los @FXML ya no son null; en el constructor sí lo serían).
     * Binding: el botón está desactivado mientras falte el usuario o la contraseña.
     */
    @FXML
    private void initialize() {
        btnEntrar.disableProperty().bind(
                txtUsuario.textProperty().isEmpty().or(txtPassword.textProperty().isEmpty()));
    }

    @FXML
    private void entrar() {
        String usuario = txtUsuario.getText().trim();
        // En un examen con BD: Servicios.usuarios().login(usuario, password)
        boolean correcto = usuario.equals("admin") && txtPassword.getText().equals("1234");
        Campos.marcar(txtUsuario, !correcto);
        Campos.marcar(txtPassword, !correcto);
        if (!correcto) {
            lblError.setText("Usuario o contraseña incorrectos.");
            txtPassword.clear();
            txtPassword.requestFocus();
            return;
        }
        Sesion.setUsuario(usuario);
        Navegador.cambiarEscena("principal.fxml", "Inventario");
    }
}
