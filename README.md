# Лабораторна робота №5 — Java 25 LTS & Kotlin Polyglot Interop

**Дисципліна:** Технології розробки на платформі Java  
**Виконав:** студент групи ІА-42 Гнітій Максим Олександрович

## Розрахунок варіанта
* Порядковий номер у списку групи ($N$): **2**
* Формула розрахунку: $V = N \bmod 3 = 2 \bmod 3 = 2$
* **Варіант 2:** Оптимізатор динамічного каталогу та цінових стратегій (`ProductBatchQuery`, `PricingSummary`, `JavaProductRepository`, `ProductCatalogOptimizer`)

## Опис проєкту
Двошаровий мультимовний модуль (Java 25 + Kotlin):
* **Java-шар (`ua.kpi.comsys.polyglot.java`):** моделі `record` із валідацією, контракт Null-Safety через JSpecify (`@NullMarked` у `package-info.java` та `@Nullable` на `findBasePrice`) і базовий репозиторій `JavaProductRepository` із затримкою 150–250 мс.
* **Kotlin-шар (`ua.kpi.comsys.polyglot.kotlin`):** Extension-функція `storeHeader()` (доступна з Java через `ProductRepositoryExtensionsKt`), паралельний сервіс `ProductCatalogOptimizer` на корутинах поверх віртуальних потоків Java 25 (`Executors.newVirtualThreadPerTaskExecutor().asCoroutineDispatcher()`) та Java-friendly ABI фасад (`@JvmStatic`, `@JvmOverloads`, `@Throws`, `CompletableFuture`).
* **Клієнт (`ua.kpi.comsys.java.HybridApp`):** демонстрація виклику Kotlin extension, `@JvmStatic` фабрики та асинхронного фасаду з аргументами за замовчуванням із Java 25.

## Запуск, тестування та верифікація байткоду
Збірка та запуск модульних тестів JUnit 5:
```bash
./gradlew build
./gradlew test
```

Запуск клієнтського додатка `HybridApp`:
```bash
./gradlew run
```

Верифікація версії байткоду Java 25 (`major version: 69`):
```bash
javap -v build/classes/kotlin/main/ua/kpi/comsys/polyglot/kotlin/*.class | grep "major version"
```
