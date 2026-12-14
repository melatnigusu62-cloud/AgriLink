package com.agrilink.demo.rmi;

import java.math.BigDecimal;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import java.util.UUID;

public interface PriceService extends Remote {
    BigDecimal getPrice(UUID productId) throws RemoteException;
    List<ProductSummary> listProducts() throws RemoteException;
}
