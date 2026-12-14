package com.agrilink.demo.socket;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class SocketPriceClient {
    public static String query(String host, int port, String command) throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 2000);
            socket.setSoTimeout(2000);
            try (BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
                 BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
                out.write(command);
                out.newLine();
                out.flush();
                String resp = in.readLine();
                if (resp == null) {
                    throw new EOFException("Server closed connection without a response.");
                }
                return resp;
            }
        }
    }

    public static void main(String[] args) throws IOException {
        System.out.println("teff-001 -> " + query("127.0.0.1", 9090, "PRICE teff-001"));
        System.out.println("unknown  -> " + query("127.0.0.1", 9090, "PRICE unknown"));
        System.out.println("invalid  -> " + query("127.0.0.1", 9090, "PING"));
    }
}
