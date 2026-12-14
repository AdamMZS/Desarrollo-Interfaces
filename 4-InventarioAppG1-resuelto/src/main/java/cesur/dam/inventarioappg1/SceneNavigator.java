package cesur.dam.inventarioappg1;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Utility class for navigating between FXML views in the application.
 * <p>
 * It holds a single shared {@link Stage} reference and swaps the scene shown on it
 * whenever a new view is requested. All members are static, so the navigator can be
 * used from anywhere without needing an instance.
 */
public class SceneNavigator {

    /**
     * The main application stage on which scenes are displayed.
     */
    private static Stage stage;

    /**
     * Registers the stage that will be used for subsequent scene navigation.
     *
     * @param stage the main application {@link Stage}
     */
    public static void setStage(Stage stage) {
        SceneNavigator.stage = stage;
    }

    /**
     * Carga la vista FXML indicada y la muestra en el stage registrado.
     * Devuelve el controlador de la vista nueva por si hay que pasarle datos:
     * {@code DetailsController c = SceneNavigator.navigateTo("details-view.fxml", "Editar"); c.cargar(equipo);}
     *
     * @param fxml  nombre del archivo FXML (dentro de {@code views/})
     * @param title título de la ventana
     * @param <T>   tipo del controlador de la vista
     * @return el controlador de la vista cargada
     * @throws RuntimeException si no se puede cargar el FXML
     */
    public static <T> T navigateTo(String fxml, String title) {
        FXMLLoader fxmlLoader = new FXMLLoader(AppG1.class.getResource("views/" + fxml));
        try {
            Scene scene = new Scene(fxmlLoader.load());
            stage.setTitle(title);
            stage.setScene(scene);
            return fxmlLoader.getController();
        } catch (IOException e) {
            throw new RuntimeException("No se puede cargar la vista " + fxml, e);
        }
    }

}
