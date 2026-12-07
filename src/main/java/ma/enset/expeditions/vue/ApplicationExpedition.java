package ma.enset.expeditions.vue;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ApplicationExpedition extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader chargeur = new FXMLLoader(getClass().getResource("expedition.fxml"));
        stage.setScene(new Scene(chargeur.load()));
        stage.setTitle("Expéditions de colis");
        ControleurExpedition controleur = chargeur.getController();
        stage.setOnHidden(e -> controleur.fermer());
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
