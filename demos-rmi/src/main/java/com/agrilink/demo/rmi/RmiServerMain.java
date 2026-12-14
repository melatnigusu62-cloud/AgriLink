package com.agrilink.demo.rmi;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RmiServerMain {
    public static void main(String[] args) throws Exception {
        Registry registry = LocateRegistry.createRegistry(1099);
        registry.rebind("priceService", new PriceServiceImpl());
        System.out.println("RMI PriceService bound on port 1099.");
        Thread.currentThread().join();
    }
}
