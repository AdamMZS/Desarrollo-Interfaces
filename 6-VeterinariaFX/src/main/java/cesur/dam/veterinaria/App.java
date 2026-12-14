package cesur.dam.veterinaria;

import cesur.dam.veterinaria.data.hibernate.HibernateUtil;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        SceneNavigator.setStage(stage);
        SceneNavigator.navigateTo("login-view.fxml", "Veterinaria · Iniciar sesión");
        stage.show();
    }

    @Override
    public void stop() {
        HibernateUtil.cerrar();     // no hace nada si se está usando JDBC
    }
}
