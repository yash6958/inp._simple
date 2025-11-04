package lk.ijse.inp;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;

public class ManageClientFromController {

    private Socket socket;
    private DataInputStream dis;
    private DataOutputStream dos;

    @FXML
    private ImageView imageView;

    @FXML
    private TextArea txtArea;

    @FXML
    private TextField txtMessage;

    @FXML
    void connectOnAction(ActionEvent event) throws IOException {

        socket = new Socket("localhost", 5000);
        dis = new DataInputStream(socket.getInputStream());
        dos = new DataOutputStream(socket.getOutputStream());
        Platform.runLater(() -> txtArea.appendText("Connected to Server!\n"));

        initialize();

    }

    @FXML
    void disConnectOnAction(ActionEvent event) throws IOException {

        dis.close();
        dos.close();
        socket.close();
    }

    @FXML
    void sendImageOnAction(ActionEvent event) throws IOException {

        FileChooser fileChooser = new FileChooser();
        File file = fileChooser.showOpenDialog(new Stage());

        if (file != null) {
            byte[] imgBytes = Files.readAllBytes(file.toPath());
            dos.writeUTF("IMAGE");
            dos.writeInt(imgBytes.length);
            dos.write(imgBytes);
            dos.flush();
            Platform.runLater(() -> txtArea.appendText(" Image Sent: " + file.getName() + "\n"));
        }
    }

    @FXML
    void sendOnAction(ActionEvent event) throws IOException {

        String msg = txtMessage.getText().trim();
        if (msg.isEmpty()) return;

        dos.writeUTF("TEXT");
        dos.writeUTF(msg);
        dos.flush();
        txtMessage.clear();

    }

    public void initialize() {

        new Thread(() -> {
            try {
                while (true) {
                    String type = dis.readUTF();

                    if (type.equals("TEXT")) {
                        String msg = dis.readUTF();
                        Platform.runLater(() -> txtArea.appendText(msg + "\n"));

                    } else if (type.equals("IMAGE")) {
                        int length = dis.readInt();
                        byte[] imgBytes = new byte[length];
                        dis.readFully(imgBytes);
                        Image image = new Image(new ByteArrayInputStream(imgBytes));
                        Platform.runLater(() -> imageView.setImage(image));
                    }
                }

            } catch (Exception e) {
//                Platform.runLater(() -> txtArea.appendText("Disconnected from server\n"));
            }
        }).start();
    }

}
