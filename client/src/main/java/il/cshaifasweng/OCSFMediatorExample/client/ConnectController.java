package il.cshaifasweng.OCSFMediatorExample.client;

import java.io.IOException;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;

/**
 * The first screen: the player types the server's address and port and connects.
 */
public class ConnectController {

    @FXML
    private TextField hostField;

    @FXML
    private TextField portField;

    @FXML
    private Button connectButton;

    @FXML
    private Label messageLabel;

    @FXML
    void connect(ActionEvent event) {
        String host = hostField.getText().trim();
        if (host.isEmpty()) {
            showError("Type the address of the server.");
            return;
        }
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException e) {
            showError("The port must be a number.");
            return;
        }
        if (port < 1 || port > 65535) {
            showError("The port must be between 1 and 65535.");
            return;
        }

        SimpleClient client = SimpleClient.getClient();
        client.setHost(host);
        client.setPort(port);

        connectButton.setDisable(true);
        messageLabel.setTextFill(Color.BLACK);
        messageLabel.setText("Connecting to " + host + ":" + port + " ...");

        // openConnection() can take a few seconds (for example with a wrong address),
        // so it runs on its own thread and the window does not freeze.
        // Only the JavaFX thread may change the screen, so the result is shown with Platform.runLater.
        Thread thread = new Thread(() -> {
            try {
                client.openConnection();
                Platform.runLater(() -> showGameScreen());
            } catch (IOException e) {
                Platform.runLater(() -> {
                    showError("Could not connect to " + host + ":" + port + ".\nCheck that the server is running.");
                    connectButton.setDisable(false);
                });
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void showGameScreen() {
        try {
            App.setRoot("game");
        } catch (IOException e) {
            showError("Could not open the game screen.");
        }
    }

    private void showError(String text) {
        messageLabel.setTextFill(Color.RED);
        messageLabel.setText(text);
    }
}
