package cl.duoc.lumenlab;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader cargador = new FXMLLoader(App.class.getResource("/cl/duoc/lumenlab/principal.fxml"));
        Scene escena = new Scene(cargador.load(), 1100, 650);
        escena.getStylesheets().add(App.class.getResource("/cl/duoc/lumenlab/estilos.css").toExternalForm());
        stage.setTitle("LumenLab — Gestión de prototipos (práctica EFT)");
        stage.setScene(escena);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
