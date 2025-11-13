package ca.ucalgary.cpsc219.a3.memorygame3;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MemoryGameApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                getClass().getResource("memorygame-view.fxml")
        );

        //Ensures the file actually exists in the build
        if (fxmlLoader.getLocation() == null) {
            throw new IOException("Could not load memorygame-view.fxml");
        }

        Scene scene = new Scene(fxmlLoader.load(), 900,800);// Load the FXML and create a scene of the specified dimensions
        stage.setTitle("Memory Game - Player vs Computer");// Title
        stage.setScene(scene); //Attach the scene to te window
        stage.setResizable(false); //Makes sure the window can reses
        stage.show(); //Displays the window

    }
    public static void main(String[] args) { //Built-in JavaFX method to initialize the uI trend
        launch();
    }
}
