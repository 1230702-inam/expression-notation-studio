package application;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public final class UiFactory {

    private UiFactory() {
    }

    public static VBox card(String title, Node... nodes) {
        VBox box = new VBox(10);
        box.setPadding(new Insets(14));
        box.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: #dbe3f1;" +
                "-fx-border-radius: 14;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 12, 0.1, 0, 3);"
        );

        Label header = new Label(title);
        header.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1f2d3d;");

        box.getChildren().add(header);
        box.getChildren().addAll(nodes);

        return box;
    }
}