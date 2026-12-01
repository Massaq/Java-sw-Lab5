package ua.kpi.comsys.polyglot.kotlin

import java.math.BigDecimal
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.future.future
import ua.kpi.comsys.polyglot.java.JavaProductRepository
import ua.kpi.comsys.polyglot.java.PricingSummary
import ua.kpi.comsys.polyglot.java.ProductBatchQuery

class ProductCatalogOptimizer(
    private val repository: JavaProductRepository
) : AutoCloseable {

    private val virtualThreadExecutor = Executors.newVirtualThreadPerTaskExecutor()
    private val loomDispatcher = virtualThreadExecutor.asCoroutineDispatcher()
    private val serviceScope = CoroutineScope(SupervisorJob() + loomDispatcher)

    suspend fun calculateBatchValue(
        query: ProductBatchQuery,
        defaultPrice: BigDecimal
    ): PricingSummary = coroutineScope {
        require(defaultPrice >= BigDecimal.ZERO) { "Default price must be non-negative" }

        val prices: List<BigDecimal> = query.productIds().map { id ->
            async(loomDispatcher) {
                repository.findBasePrice(id) ?: defaultPrice
            }
        }.awaitAll()

        val sum = prices.fold(BigDecimal.ZERO, BigDecimal::add)
        PricingSummary(prices.size, sum, listOf(query.categoryFilter()))
    }

    @JvmOverloads
    @Throws(IllegalArgumentException::class)
    fun calculateBatchValueAsync(
        productIds: List<Long>,
        defaultPrice: BigDecimal = BigDecimal.TEN
    ): CompletableFuture<PricingSummary> {
        if (productIds.isEmpty()) {
            throw IllegalArgumentException("productIds must not be empty")
        }
        if (defaultPrice < BigDecimal.ZERO) {
            throw IllegalArgumentException("defaultPrice must be non-negative")
        }

        val query = ProductBatchQuery(productIds, "GENERAL")
        return serviceScope.future(loomDispatcher) {
            calculateBatchValue(query, defaultPrice)
        }
    }

    override fun close() {
        loomDispatcher.close()
        virtualThreadExecutor.close()
    }

    companion object {
        @JvmStatic
        fun create(repository: JavaProductRepository): ProductCatalogOptimizer =
            ProductCatalogOptimizer(repository)
    }
}
