package cesur.dam.inventarioappg1.controllers;

import cesur.dam.inventarioappg1.SceneNavigator;
import cesur.dam.inventarioappg1.data.DataSourceFactory;
import cesur.dam.inventarioappg1.data.EquipoJdbcDAO;
import cesur.dam.inventarioappg1.models.Equipo;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Vista "create": formulario para dar de alta un equipo y guardarlo en la base de datos.
 */
public class DetailsController implements Initializable {

    @FXML
    private Label welcomeText;
    @FXML
    private TextField txtName;
    @FXML
    private ChoiceBox<String> choiceCategory;
    @FXML
    private CheckBox chkAvailable;
    @FXML
    private Label lblError;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        /*
            ChoiceBox  \
            ListView    \ Observable .getItems() .setItems()
            TableView   /
         */
        ObservableList<String> categories = FXCollections.observableArrayList();
        choiceCategory.setItems(categories);

        categories.add("Keyboard");
        categories.add("Laptop");

        choiceCategory.getItems().add("Gamepad");
        choiceCategory.getItems().add("Monitor");
        choiceCategory.getItems().add("Computer");
        choiceCategory.getItems().add("Printer");

        choiceCategory.getSelectionModel().selectFirst();
        chkAvailable.setSelected(true);
    }

    @FXML
    public void save(ActionEvent actionEvent) {
        if (hasEmptyFields()) {
            lblError.setText("El nombre y la categoría son obligatorios.");
            return;
        }

        // El id no se pide: lo genera la base de datos (AUTO_INCREMENT) y save() lo rellena
        Equipo equipment = new Equipo();
        equipment.setNombre(txtName.getText().trim());
        equipment.setCategoria(choiceCategory.getValue());
        equipment.setDisponible(chkAvailable.isSelected());

        try {
            var dao = new EquipoJdbcDAO(DataSourceFactory.getDataSource());
            dao.save(equipment);
        } catch (RuntimeException e) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Error");
            error.setHeaderText("No se ha podido guardar el equipo");
            error.setContentText(e.getMessage());
            error.showAndWait();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Guardar");
        alert.setHeaderText(null);
        alert.setContentText("Equipo guardado con id " + equipment.getId() + ":\n"
                + equipment.getNombre() + " | " + equipment.getCategoria() + " | "
                + (equipment.getDisponible() ? "disponible" : "no disponible"));
        alert.showAndWait();

        // Al volver, MainController.initialize vuelve a leer la tabla y sale el nuevo
        SceneNavigator.navigateTo("main-view.fxml", "Inventario de equipos");
    }

    private boolean hasEmptyFields() {
        return txtName.getText().isBlank() || choiceCategory.getValue() == null;
    }

    @FXML
    public void goBack(ActionEvent actionEvent) {
        SceneNavigator.navigateTo("main-view.fxml", "Inventario de equipos");
    }
}
