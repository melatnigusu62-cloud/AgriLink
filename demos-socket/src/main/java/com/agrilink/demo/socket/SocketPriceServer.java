package com.agrilink.demo.socket;

import java.io.*;
import java.math.BigDecimal;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Bounded TCP socket server supporting PRICE <productId> lookups over UTF-8 lines.
 */
public class SocketPriceServer implements AutoCloseable {
    public static final Map<String, BigDecimal> SAMPLE_CATALOGUE = Map.of(
            "teff-001", new BigDecimal("9800.00"),
            "maize-002", new BigDecimal("4200.00"),
            "honey-003", new BigDecimal("720.00")
    );

    private final ServerSocket serverSocket;
    private volatile boolean running = true;

    public SocketPriceServer(int port) throws IOException {
        this.serverSocket = new ServerSocket(port);
    }

    public int getLocalPort() {
        return serverSocket.getLocalPort();
    }

    public void serveLoop() {
        while (running && !serverSocket.isClosed()) {
            try (Socket client = serverSocket.accept()) {
                client.setSoTimeout(3000);
                handleConnection(client);
            } catch (IOException ex) {
                if (running) {
                    System.err.println("Socket connection error: " + ex.getMessage());
                }
            }
        }
    }

    private void handleConnection(Socket client) throws IOException {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
             BufferedWriter out = new BufferedWriter(new OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8))) {
            String line = in.readLine();
            String response = processLine(line);
            out.write(response);
            out.newLine();
            out.flush();
        }
    }

    public static String processLine(String line) {
        if (line == null || line.isBlank()) {
            return "ERR BAD_REQUEST";
        }
        String[] parts = line.trim().split("\\s+");
        if (parts.length != 2 || !"PRICE".equals(parts[0])) {
            return "ERR BAD_REQUEST";
        }
        BigDecimal price = SAMPLE_CATALOGUE.get(parts[1]);
        return price != null ? "OK " + price.toPlainString() : "ERR NOT_FOUND";
    }

    @Override
    public void close() throws IOException {
        running = false;
        serverSocket.close();
    }

    public static void main(String[] args) throws IOException {
        try (SocketPriceServer server = new SocketPriceServer(9090)) {
            System.out.println("SocketPriceServer listening on port " + server.getLocalPort());
            server.serveLoop();
        }
    }
}
