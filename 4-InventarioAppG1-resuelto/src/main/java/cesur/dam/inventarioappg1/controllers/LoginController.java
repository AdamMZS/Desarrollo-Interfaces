package cesur.dam.inventarioappg1.controllers;

import cesur.dam.inventarioappg1.SceneNavigator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    /** No hay tabla de usuarios en la BD: credenciales fijas para el ejercicio. */
    private static final String USUARIO = "admin";
    private static final String PASSWORD = "admin";

    @FXML
    private TextField txtUser;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private Label lblError;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
    }

    @FXML
    public void login(ActionEvent actionEvent) {
        String user = txtUser.getText().trim();
        String password = txtPassword.getText();

        if (user.isEmpty() || password.isEmpty()) {
            lblError.setText("Escribe el usuario y la contraseña.");
            return;
        }
        if (!user.equals(USUARIO) || !password.equals(PASSWORD)) {
            lblError.setText("Usuario o contraseña incorrectos.");
            txtPassword.clear();
            return;
        }
        SceneNavigator.navigateTo("main-view.fxml", "Inventario de equipos");
    }
}
