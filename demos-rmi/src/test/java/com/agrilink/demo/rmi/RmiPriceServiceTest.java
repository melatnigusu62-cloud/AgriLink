package com.agrilink.demo.rmi;

import java.math.BigDecimal;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RmiPriceServiceTest {

    @Test
    void bindsAndInvokesRemotePriceService() throws Exception {
        PriceServiceImpl impl = new PriceServiceImpl();
        Registry registry = LocateRegistry.createRegistry(11099);
        try {
            registry.rebind("priceService", impl);
            PriceService stub = (PriceService) LocateRegistry.getRegistry("127.0.0.1", 11099).lookup("priceService");
            assertEquals(new BigDecimal("9800.00"), stub.getPrice(PriceServiceImpl.TEFF_ID));
            assertEquals(2, stub.listProducts().size());
        } finally {
            UnicastRemoteObject.unexportObject(impl, true);
        }
    }
}
