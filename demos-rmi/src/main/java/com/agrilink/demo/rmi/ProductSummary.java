package com.agrilink.demo.rmi;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

public record ProductSummary(UUID id, String name, BigDecimal price) implements Serializable {}
