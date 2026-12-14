package com.agrilink.demo.socket;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SocketPriceServerTest {

    @Test
    void exchangesPriceNotFoundAndBadRequestMessagesOverTcp() throws Exception {
        try (SocketPriceServer server = new SocketPriceServer(0)) {
            int port = server.getLocalPort();
            Thread t = new Thread(server::serveLoop);
            t.setDaemon(true);
            t.start();

            assertEquals("OK 9800.00", SocketPriceClient.query("127.0.0.1", port, "PRICE teff-001"));
            assertEquals("ERR NOT_FOUND", SocketPriceClient.query("127.0.0.1", port, "PRICE missing"));
            assertEquals("ERR BAD_REQUEST", SocketPriceClient.query("127.0.0.1", port, "INVALID"));
        }
    }
}
