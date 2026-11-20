package dentalclinic;

import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCombination;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.scene.paint.Color;

public class Main extends Application{

    public static void main(String[] args){
        // Marks the start of the JavaFX Application lifecycle
        // Eventually causes JavaFX to call my start() method
        launch(args);
    }

    // If I inherited 'Application', I am required to override a method called start()
    @Override
    public void start(Stage stage) throws Exception {

        // Group - container that can hold visual elements such as
        // buttons, labels, images, text fields
        // Container inside the Scene or the page
        // We can also use VBox() - arranges its children vertically
        Group root = new Group();

        // Scene - is the entire page
        Scene scene = new Scene(root, Color.LIGHTSKYBLUE);
        Image icon = new Image("toothLogo.jpg");

        Text text = new Text();
        text.setText("Hello!");
        text.setX(25);
        text.setY(25);

        stage.getIcons().add(icon);

        // Names your application window
        stage.setTitle("Demo Project");

        root.getChildren().add(text);

        // Attach the scene to our stage
        stage.setScene(scene);

        stage.setWidth(550);
        stage.setHeight(550);

        // You cannot resize your application window anymore
        // stage.setResizable(false);

        // Displays your application window in full screen mode
        // stage.setFullScreen(true);

        // Sends a message that JavaFX displays when the application enters fullscreen mode
        // stage.setFullScreenExitHint("You can't escape unless you press 'Q'");

        // Specifies which keyboard combination the user needs to press to exit the fullscreen mode
        // KeyCombination - JavaFX class that represents keyboard combinations
        // valueOf - static method that converts a String to a KeyCombination object
        stage.setFullScreenExitKeyCombination(KeyCombination.valueOf("q"));

        // Make your application window visible
        stage.show();
    }
}
