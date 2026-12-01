package ua.kpi.comsys.polyglot.java;

import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class JavaProductRepository {

    private final Map<Long, BigDecimal> productCatalog;

    public JavaProductRepository() {
        this.productCatalog = Map.of(
                101L, new BigDecimal("199.99"),
                102L, new BigDecimal("49.50"),
                103L, new BigDecimal("1250.00"),
                104L, new BigDecimal("89.95"),
                105L, new BigDecimal("340.00")
        );
    }

    public @Nullable BigDecimal findBasePrice(long productId) {
        try {
            long delayMs = ThreadLocalRandom.current().nextLong(150L, 251L);
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
        return productCatalog.get(productId);
    }

    public String getStoreLocation() {
        return "KPI-COMSYS-MAIN";
    }
}
