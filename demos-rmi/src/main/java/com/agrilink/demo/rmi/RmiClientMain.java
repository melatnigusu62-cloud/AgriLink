package com.agrilink.demo.rmi;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RmiClientMain {
    public static void main(String[] args) {
        try {
            Registry registry = LocateRegistry.getRegistry("127.0.0.1", 1099);
            PriceService service = (PriceService) registry.lookup("priceService");
            System.out.println("Catalogue via RMI: " + service.listProducts());
            System.out.println("Teff price via RMI: " + service.getPrice(PriceServiceImpl.TEFF_ID));
        } catch (NotBoundException | RemoteException ex) {
            System.err.println("RMI invocation failed: " + ex.getMessage());
        }
    }
}
