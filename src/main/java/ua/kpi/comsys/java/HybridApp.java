package ua.kpi.comsys.java;

import ua.kpi.comsys.polyglot.java.JavaProductRepository;
import ua.kpi.comsys.polyglot.java.PricingSummary;
import ua.kpi.comsys.polyglot.kotlin.ProductCatalogOptimizer;
import ua.kpi.comsys.polyglot.kotlin.ProductRepositoryExtensionsKt;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class HybridApp {
    public static void main(String[] args) {
        System.out.println("=== Java 25 + Kotlin Polyglot Interop Application ===");

        // 1. Initialize JavaProductRepository
        var repo = new JavaProductRepository();

        // 2. Call Kotlin extension method as static method of generated *Kt class
        String badge = ProductRepositoryExtensionsKt.storeHeader(repo);
        System.out.println("Extension Result: " + badge);

        // 3. Initialize Kotlin service via @JvmStatic factory without .Companion
        try (var service = ProductCatalogOptimizer.create(repo)) {
            // 4. Call async Kotlin facade with default arguments (@JvmOverloads)
            List<Long> productIds = List.of(101L, 102L, 999L, 103L, 888L);
            CompletableFuture<PricingSummary> future = service.calculateBatchValueAsync(productIds);
            var result = future.join();
            System.out.println("Processed result: " + result);
        }
    }
}
