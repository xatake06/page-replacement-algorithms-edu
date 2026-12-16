package client;

import protocol.ReplacementRequest;
import protocol.ReplacementResponse;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class Client {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    public void connect(String host, int port) throws IOException {
        socket = new Socket(host, port);
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());
    }

    public ReplacementResponse sendRequest(ReplacementRequest request) throws IOException, ClassNotFoundException {
        out.writeObject(request);
        out.flush();
        out.reset();
        return (ReplacementResponse) in.readObject();
    }

    public void close() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
    }
}
