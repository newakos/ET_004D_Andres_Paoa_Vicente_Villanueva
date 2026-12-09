import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ventana.fxml"));
        Parent root = loader.load();

        stage.setTitle("ArteMuro - Gestión de Decoración Mural");
        stage.setScene(new Scene(root));
        stage.setMinWidth(820);
        stage.setMinHeight(520);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
