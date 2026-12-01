package ua.kpi.comsys.polyglot;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import ua.kpi.comsys.polyglot.java.JavaProductRepository;
import ua.kpi.comsys.polyglot.java.PricingSummary;
import ua.kpi.comsys.polyglot.java.ProductBatchQuery;
import ua.kpi.comsys.polyglot.kotlin.ProductCatalogOptimizer;
import ua.kpi.comsys.polyglot.kotlin.ProductRepositoryExtensionsKt;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PolyglotInteropTest {

    @Test
    void extensionFunction_ShouldBeCallableStaticallyFromJava() {
        var repo = new JavaProductRepository();
        assertEquals("<< STORE: KPI-COMSYS-MAIN >>", ProductRepositoryExtensionsKt.storeHeader(repo));
    }

    @Test
    @Timeout(2)
    void calculateBatchValueAsync_ShouldUseDefaultPriceForMissingProductsAndRunInParallel() {
        var repo = new JavaProductRepository();
        try (var optimizer = ProductCatalogOptimizer.create(repo)) {
            // 101=199.99, 102=49.50, 999=null (fallback 10), 888=null (fallback 10)
            List<Long> ids = List.of(101L, 102L, 999L, 888L);

            long start = System.currentTimeMillis();
            PricingSummary summary = optimizer.calculateBatchValueAsync(ids).join();
            long elapsed = System.currentTimeMillis() - start;

            assertEquals(4, summary.processedCount());
            assertEquals(new BigDecimal("269.49"), summary.totalCatalogValue());
            assertEquals(List.of("GENERAL"), summary.categories());
            // 4 items * 150-250ms sequentially would take >= 600ms; in parallel on Virtual Threads < 600ms
            assertTrue(elapsed < 600, "Expected parallel execution on virtual threads, took " + elapsed + "ms");
        }
    }

    @Test
    @Timeout(2)
    void calculateBatchValueAsync_ShouldSupportExplicitFallbackPrice() {
        var repo = new JavaProductRepository();
        try (var optimizer = ProductCatalogOptimizer.create(repo)) {
            PricingSummary summary = optimizer
                    .calculateBatchValueAsync(List.of(105L, 777L), new BigDecimal("25.50"))
                    .join();

            assertEquals(2, summary.processedCount());
            assertEquals(new BigDecimal("365.50"), summary.totalCatalogValue());
        }
    }

    @Test
    void validation_ShouldThrowIllegalArgumentException() {
        var repo = new JavaProductRepository();
        try (var optimizer = ProductCatalogOptimizer.create(repo)) {
            assertThrows(IllegalArgumentException.class, () ->
                    optimizer.calculateBatchValueAsync(List.of()));
            assertThrows(IllegalArgumentException.class, () ->
                    optimizer.calculateBatchValueAsync(List.of(101L), new BigDecimal("-1.00")));
        }

        assertThrows(NullPointerException.class, () -> new ProductBatchQuery(null, "TECH"));
        assertThrows(NullPointerException.class, () -> new ProductBatchQuery(List.of(1L), null));
    }
}
