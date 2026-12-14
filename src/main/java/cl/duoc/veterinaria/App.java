package cl.duoc.veterinaria;

import cl.duoc.veterinaria.dao.AtencionDAOImpl;
import cl.duoc.veterinaria.dao.TutorDAOImpl;
import cl.duoc.veterinaria.repository.VeterinariaRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    private static VeterinariaRepository repository;

    @Override
    public void start(Stage primaryStage) throws Exception {
        repository = new VeterinariaRepository(new AtencionDAOImpl(), new TutorDAOImpl());

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/veterinaria/view/MainView.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 1050, 650);
        scene.getStylesheets().add(getClass().getResource("/cl/duoc/veterinaria/view/estilos.css").toExternalForm());

        primaryStage.setTitle("Clínica Veterinaria Patitas Felices - Gestión de Atenciones");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(950);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    public static VeterinariaRepository getRepository() {
        return repository;
    }

    public static void main(String[] args) {
        launch(args);
    }
}