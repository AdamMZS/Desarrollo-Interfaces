package cesur.dam.veterinaria;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controlador de navegación (como el del profe): cambia la escena de la ventana principal.
 * Los FXML van en resources/cesur/dam/veterinaria/views/.
 * A cada escena le añade estilos.css: en el FXML solo tienes que poner styleClass="...".
 */
public final class SceneNavigator {

    private static Stage stage;

    private SceneNavigator() {
    }

    public static void setStage(Stage principal) {
        stage = principal;
    }

    public static Stage getStage() {
        return stage;
    }

    /**
     * Carga la vista y la pone en la ventana. Devuelve el controlador de la vista nueva
     * para pasarle datos:  FormController f = SceneNavigator.navigateTo("form-view.fxml", "Editar"); f.cargar(m);
     */
    public static <T> T navigateTo(String fxml, String title) {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("views/" + fxml));
        try {
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(App.class.getResource("estilos.css").toExternalForm());
            stage.setTitle(title);
            stage.setScene(scene);
            stage.centerOnScreen();
            return loader.getController();
        } catch (IOException e) {
            throw new RuntimeException("No se puede cargar la vista " + fxml, e);
        }
    }
}
