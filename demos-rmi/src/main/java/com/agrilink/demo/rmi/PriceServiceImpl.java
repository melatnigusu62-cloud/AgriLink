package com.agrilink.demo.rmi;

import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PriceServiceImpl extends UnicastRemoteObject implements PriceService {
    public static final UUID TEFF_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    public static final UUID MAIZE_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

    private final Map<UUID, ProductSummary> catalogue = Map.of(
            TEFF_ID, new ProductSummary(TEFF_ID, "White Magna Teff", new BigDecimal("9800.00")),
            MAIZE_ID, new ProductSummary(MAIZE_ID, "White Maize", new BigDecimal("4200.00"))
    );

    public PriceServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public BigDecimal getPrice(UUID productId) throws RemoteException {
        ProductSummary item = catalogue.get(productId);
        if (item == null) {
            throw new RemoteException("Product not found: " + productId);
        }
        return item.price();
    }

    @Override
    public List<ProductSummary> listProducts() throws RemoteException {
        return List.copyOf(catalogue.values());
    }
}
