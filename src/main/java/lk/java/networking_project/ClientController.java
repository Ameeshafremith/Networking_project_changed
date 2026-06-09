package lk.java.networking_project;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class ClientController {

    DataOutputStream dataOutputStream;
    DataInputStream dataInputStream;
    Socket remoteSocket;
    String username;

    @FXML private TextArea txtArea;
    @FXML private TextField txtMessage;

    @FXML
    void sendOnAction(ActionEvent event) {
        String text = txtMessage.getText().trim();
        if (text.isEmpty()) return;

        String message = "[" + username + "]: " + text;
        try {
            dataOutputStream.writeUTF(message);
            dataOutputStream.flush();

            Platform.runLater(() -> {
                txtArea.appendText("You: " + text + "\n");
                txtMessage.clear();
            });
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void deleteOnAction(ActionEvent event) throws IOException {
        remoteSocket.close();
    }

    /*String setUsername(String username) {
        this.username = username;
        return username;
    }*/

    public void initialize() {

        Platform.runLater(() -> {
            TextInputDialog dialog = new TextInputDialog("User");
            dialog.setTitle("Auction");
            dialog.setHeaderText("Enter your username:");
            dialog.showAndWait().ifPresent(name -> username = name);
        });

        new Thread(() -> {
            try {
                remoteSocket = new Socket("127.0.0.1", 6000);
                dataOutputStream = new DataOutputStream(remoteSocket.getOutputStream());
                dataInputStream = new DataInputStream(remoteSocket.getInputStream());

                while (true) {
                    String message = dataInputStream.readUTF();
                    Platform.runLater(() -> txtArea.appendText(message + "\n"));
                }
            } catch (IOException e) {
                Platform.runLater(() -> txtArea.appendText("Disconnected from server.\n"));
            }
        }).start();
    }
}
