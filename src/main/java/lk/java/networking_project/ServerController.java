package lk.java.networking_project;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class ServerController {

    int Highest_Bid = 5000;
    ServerSocket serverSocket;
    List<DataOutputStream> clientOutputStreams = new ArrayList<>();
    String username;

    @FXML private TextArea txtArea;
    @FXML private TextField txtMessage;

    @FXML
    void sendOnAction(ActionEvent event) {
        String msg = "[Server]: " + txtMessage.getText();
        broadcast(msg, null);
        Platform.runLater(() -> {
            txtArea.appendText(msg + "\n");
            txtMessage.clear();
        });
    }

    private synchronized void broadcast(String message, DataOutputStream sender) {
        for (DataOutputStream dos : clientOutputStreams) {
            if (dos != sender) {
                try {
                    dos.writeUTF(message);
                    dos.flush();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void initialize() {
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(6000);
                Platform.runLater(() -> txtArea.appendText("[Auction Server Started - Port 6000]\n"));
                Platform.runLater(() -> txtArea.appendText("[Item: Vintage Watch | Starting Price: " + Highest_Bid + "]\n"));

                while (true) {
                    Socket clientSocket = serverSocket.accept();
                    DataOutputStream dos = new DataOutputStream(clientSocket.getOutputStream());
                    DataInputStream dis = new DataInputStream(clientSocket.getInputStream());

                    synchronized (clientOutputStreams) {
                        clientOutputStreams.add(dos);
                    }

                    Platform.runLater(() -> txtArea.appendText("Client connected : " + username + "\n"));

                    new Thread(() -> handleClient(clientSocket, dis, dos)).start();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void handleClient(Socket socket, DataInputStream dis, DataOutputStream dos) {
        try {
            while (true) {
                String message = dis.readUTF();
                
                if (message.contains("]:")) {
                    String clientName = message.substring(1, message.indexOf("]"));
                    String bidPart = message.substring(message.indexOf(":") + 1).trim();

                    try {
                        int bidAmount = Integer.parseInt(bidPart);

                        if (bidAmount > Highest_Bid) {
                            Highest_Bid = bidAmount;
                            String accepted = "BID ACCEPTED - " + clientName + " : LKR " + bidAmount;
                            Platform.runLater(() -> txtArea.appendText(accepted + "\n"));
                            broadcast(accepted, null);
                        } else {
                            String rejected = "BID REJECTED - " + clientName + " : LKR " + bidAmount + " (Current highest: LKR " + Highest_Bid + ")";
                            Platform.runLater(() -> txtArea.appendText(rejected + "\n"));
                            try {
                                dos.writeUTF(rejected);
                                dos.flush();
                            } catch (IOException ex) {
                                ex.printStackTrace();
                            }
                        }

                    } catch (NumberFormatException e) {
                        Platform.runLater(() -> txtArea.appendText(message + "\n"));
                        broadcast(message, dos);
                    }

                } else {
                    Platform.runLater(() -> txtArea.appendText(message + "\n"));
                    broadcast(message, dos);
                }
            }

        } catch (IOException e) {
            synchronized (clientOutputStreams) {
                clientOutputStreams.remove(dos);
            }
            Platform.runLater(() -> txtArea.appendText("Client disconnected.\n"));
        }
    }
}