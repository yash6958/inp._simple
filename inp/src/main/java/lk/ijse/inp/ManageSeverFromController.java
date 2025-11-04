package lk.ijse.inp;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class ManageSeverFromController {

    private ServerSocket serverSocket;
    private final List<ClientHandler> clients = new ArrayList<>();
    private int clientCount = 0;

    @FXML
    private ImageView imageView;

    @FXML
    private TextArea txtArea;

    @FXML
    private TextField txtMessage;

    @FXML
    void sendImageOnAction(ActionEvent event) throws IOException {

        FileChooser fileChooser = new FileChooser();
        File file = fileChooser.showOpenDialog(new Stage());

        if (file != null) {
            byte[] imgBytes = Files.readAllBytes(file.toPath());
            broadcastImage(imgBytes);
            Platform.runLater(() -> txtArea.appendText("Server Sent Image: " + file.getName() + "\n"));
        }
    }

    @FXML
    void sendOnAction(ActionEvent event) {

        String msg = "Server: " + txtMessage.getText();
        broadcastText(msg);
        txtMessage.clear();
    }

    public void initialize() {
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(5000);
                Platform.runLater(() -> txtArea.appendText("Server started. \nWaiting for clients...\n"));

                while (true) {
                    Socket socket = serverSocket.accept();
                    clientCount++;
                    String clientName = "Client" + clientCount;

                    ClientHandler handler = new ClientHandler(socket, clientName);
                    clients.add(handler);

                    Platform.runLater(() -> txtArea.appendText( clientName + " connected!\n"));
                    new Thread(handler).start();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private class ClientHandler implements Runnable {

        Socket socket;
        DataInputStream dis;
        DataOutputStream dos;
        String name;

        ClientHandler(Socket socket, String name) throws IOException {

            this.socket = socket;
            this.name = name;
            this.dis = new DataInputStream(socket.getInputStream());
            this.dos = new DataOutputStream(socket.getOutputStream());
        }

        @Override
        public void run() {
            try {
                while (true) {
                    String type = dis.readUTF();

                    if (type.equals("TEXT")) {
                        String msg = dis.readUTF();
                        String formatted = name + ": " + msg;
                        broadcastText(formatted);
                    } else if (type.equals("IMAGE")) {
                        int length = dis.readInt();
                        byte[] imgBytes = new byte[length];
                        dis.readFully(imgBytes);
                        broadcastImage(imgBytes);
                    }
                }
            } catch (Exception e) {
                clients.remove(this);
                broadcastText(name + " disconnected");
            }
        }
    }

    private void broadcastText(String msg) {
        Platform.runLater(() -> txtArea.appendText(msg + "\n"));

        synchronized (clients) {
            for (ClientHandler client : clients) {
                try {
                    client.dos.writeUTF("TEXT");
                    client.dos.writeUTF(msg);
                    client.dos.flush();
                } catch (IOException ignored) {}
            }
        }
    }

    private void broadcastImage(byte[] imgBytes) {

        Platform.runLater(() -> txtArea.appendText("Image Broadcasted\n"));

        synchronized (clients) {
            for (ClientHandler client : clients) {
                try {
                    client.dos.writeUTF("IMAGE");
                    client.dos.writeInt(imgBytes.length);
                    client.dos.write(imgBytes);
                    client.dos.flush();
                } catch (IOException ignored) {
                }
            }
        }
    }
}
