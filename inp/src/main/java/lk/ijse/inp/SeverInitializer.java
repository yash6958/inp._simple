package lk.ijse.inp;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SeverInitializer extends Application {

    public static void main(String[] args) {
        launch(args);
    }
    @Override
    public void start(Stage stage) throws Exception {
        stage.setScene(new Scene(FXMLLoader.load(getClass()
                .getResource("/lk/ijse/inp/server.fxml"))));
        stage.setTitle("Server");
        stage.show();
    }
}
