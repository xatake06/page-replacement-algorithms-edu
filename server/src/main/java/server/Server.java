package server;

import protocol.AlgorithmParams;
import protocol.ClockParams;
import protocol.LRUParams;
import protocol.ReplacementRequest;
import protocol.ReplacementResponse;
import protocol.ReplacementResult;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import algorithms.Clock;
import algorithms.LRU;

public class Server {
    private final int port;
    private final UI ui;
    private final InetAddress ip;
    private final int backlog = 50;
    private final ExecutorService threadPool = Executors.newCachedThreadPool();
    
    private final LRU lru = new LRU();
    private final Clock clock = new Clock();

    public Server(int port, UI ui, String ip) throws UnknownHostException {
        this.port = port;
        this.ui = ui;
        this.ip = InetAddress.getByName(ip);
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port, backlog, ip)) {
            ui.log("Сервер запущен на " + ip + ":" + port);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                ui.log("Подключился клиент: " + clientSocket.getInetAddress());
                threadPool.submit(() -> handleClient(clientSocket));
            }
        } finally {
            threadPool.shutdown();
        }
    }

    private void handleClient(Socket clientSocket) {
        try (clientSocket;
             ObjectOutputStream out = new ObjectOutputStream(clientSocket.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(clientSocket.getInputStream())) {

            while (true) {
                Object raw = in.readObject();

                if (raw instanceof ReplacementRequest req) {
                    ui.log("Получен запрос от " + clientSocket.getInetAddress());
                    
                    ReplacementResponse response;
                    
                    try {
                        ReplacementResult result = processRequest(req);
                        response = ReplacementResponse.ok(result);
                    } catch (IllegalArgumentException e) {
                        ui.logError("Ошибка валидации запроса: " + e.getMessage());
                        response = ReplacementResponse.error(e.getMessage());
                    }

                    out.writeObject(response);
                    out.flush();
                    out.reset();
                } else {
                    ui.logError("Неизвестный тип данных от " + clientSocket.getInetAddress());
                    out.writeObject(ReplacementResponse.error("Неверный формат запроса"));
                    out.flush();
                    out.reset();
                }
            }

        } catch (EOFException e) {
            ui.log("Клиент отключился: " + clientSocket.getInetAddress());
        } catch (Exception e) {
            ui.logError("Ошибка с клиентом " + clientSocket.getInetAddress() + ": " + e.getMessage());
        }
    }

    private ReplacementResult processRequest(ReplacementRequest req) {
        AlgorithmParams params = req.params();

        if (params instanceof LRUParams lruParams) {
        	return lru.run(req.referenseSequence(), req.initialFrames(), lruParams.initialCallOrder());
        } else if (params instanceof ClockParams clockParams) {
        	return clock.run(req.referenseSequence(), req.initialFrames(), clockParams.initialReferenceBits());
        }

        throw new IllegalArgumentException("Неподдерживаемые параметры алгоритма");
    }
}
