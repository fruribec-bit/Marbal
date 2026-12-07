package cl.duoc.casomarbal;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/casomarbal/view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Marbal — Gestión de Señalización e Instalación de Semáforos");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
