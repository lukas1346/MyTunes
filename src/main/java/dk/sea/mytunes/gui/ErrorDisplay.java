package dk.sea.mytunes.gui;

import javafx.scene.control.Alert;

import java.io.IOException;
import java.sql.SQLException;

public class ErrorDisplay {

    public static void displayError(Throwable t) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Something went wrong");
        alert.setHeaderText("An error occurred");

        if (t instanceof SQLException) {
            alert.setContentText("Database error: " + t.getMessage());
        } else if (t instanceof IOException) {
            alert.setContentText("File error: " + t.getMessage());
        } else {
            alert.setContentText("Unexpected error: " + t.getMessage());
        }

        alert.showAndWait();
    }
}
