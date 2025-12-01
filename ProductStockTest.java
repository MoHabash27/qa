package test;

import main.java.ProductStock;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ProductStockTest {

    private ProductStock stock;

    @BeforeAll
    static void setupAll() {
        System.out.println(">>> STARTING PRODUCTSTOCK TEST SUITE");
    }

    @BeforeEach
    void setup() {
        stock = new ProductStock("P1", "WH-A1", 10, 5, 100);
    }

    @AfterEach
    void tearDown() {
        System.out.println("Test finished.");
    }

    @AfterAll
    static void doneAll() {
        System.out.println(">>> FINISHED TEST SUITE");
    }

    // -------------------------------------------------------
    // Constructor tests
    // -------------------------------------------------------

    @Test
    @Tag("sanity")
    @DisplayName("Valid construction should set fields correctly")
    void testValidConstructor() {
        assertAll(
                () -> assertEquals("P1", stock.getProductId()),
                () -> assertEquals("WH-A1", stock.getLocation()),
                () -> assertEquals(10, stock.getOnHand()),
                () -> assertEquals(0, stock.getReserved()),
                () -> assertEquals(5, stock.getReorderThreshold()),
                () -> assertEquals(100, stock.getMaxCapacity())
        );
    }

    @Test
    @DisplayName("Invalid constructor parameters should throw exceptions")
    void testInvalidConstructor() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("", "A", 1, 1, 10));

        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("P", "", 1, 1, 10));

        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("P", "A", -1, 1, 10));

        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("P", "A", 1, -1, 10));

        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("P", "A", 1, 1, 0));

        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("P", "A", 20, 1, 10)); // exceeds capacity
    }

    // -------------------------------------------------------
    // addStock tests
    // -------------------------------------------------------

    @Nested
    @DisplayName("AddStock tests")
    class AddStockTests {

        @Test
        @Tag("regression")
        void testAddStockNormal() {
            stock.addStock(20);
            assertEquals(30, stock.getOnHand());
        }

        @ParameterizedTest
        @ValueSource(ints = {1, 5, 10})
        @DisplayName("AddStock with multiple valid amounts")
        void testAddStockParameterized(int amount) {
            int expected = stock.getOnHand() + amount;
            stock.addStock(amount);
            assertEquals(expected, stock.getOnHand());
        }

        @Test
        void testAddStockInvalidAmount() {
            assertThrows(IllegalArgumentException.class, () -> stock.addStock(0));
            assertThrows(IllegalArgumentException.class, () -> stock.addStock(-5));
        }

        @Test
        void testAddStockExceedCapacity() {
            assertThrows(IllegalStateException.class, () -> stock.addStock(500));
        }
    }

    // -------------------------------------------------------
    // reserve / release / ship tests
    // -------------------------------------------------------

    @Test
    void testReserveNormal() {
        stock.reserve(5);
        assertEquals(5, stock.getReserved());
        assertEquals(5, stock.getAvailable());
    }

    @Test
    void testReserveExceedAvailable() {
        assertThrows(IllegalStateException.class, () -> stock.reserve(20));
    }

    @Test
    void testReleaseReservationNormal() {
        stock.reserve(5);
        stock.releaseReservation(3);
        assertEquals(2, stock.getReserved());
    }

    @Test
    void testReleaseReservationTooMuch() {
        assertThrows(IllegalStateException.class, () -> stock.releaseReservation(1));
    }

    @Test
    void testShipReservedNormal() {
        stock.reserve(4);
        stock.shipReserved(4);

        assertEquals(6, stock.getOnHand());
        assertEquals(0, stock.getReserved());
    }

    @Test
    void testShipReservedExceedsReserved() {
        assertThrows(IllegalStateException.class, () -> stock.shipReserved(1));
    }

    // -------------------------------------------------------
    // removeDamaged tests
    // -------------------------------------------------------

    @Test
    void testRemoveDamagedNormal() {
        stock.removeDamaged(3);
        assertEquals(7, stock.getOnHand());
    }

    @Test
    void testRemoveDamagedTooMuch() {
        assertThrows(IllegalStateException.class, () -> stock.removeDamaged(20));
    }

    // -------------------------------------------------------
    // Reorder logic
    // -------------------------------------------------------

    @Test
    @DisplayName("Reorder needed when available < threshold")
    void testReorderNeeded() {
        stock.reserve(6); // leaves available = 4 < threshold 5
        assertTrue(stock.isReorderNeeded());
    }

    @Test
    void testReorderNotNeeded() {
        assertFalse(stock.isReorderNeeded());
    }

    // -------------------------------------------------------
    // Updating thresholds / capacity
    // -------------------------------------------------------

    @Test
    void testUpdateReorderThreshold() {
        stock.updateReorderThreshold(20);
        assertEquals(20, stock.getReorderThreshold());
    }

    @Test
    void testUpdateReorderThresholdInvalid() {
        assertThrows(IllegalArgumentException.class, () -> stock.updateReorderThreshold(-1));
        assertThrows(IllegalArgumentException.class, () -> stock.updateReorderThreshold(5000));
    }

    @Test
    void testUpdateMaxCapacityNormal() {
        stock.updateMaxCapacity(200);
        assertEquals(200, stock.getMaxCapacity());
    }

    @Test
    void testUpdateMaxCapacityInvalid() {
        assertThrows(IllegalArgumentException.class, () -> stock.updateMaxCapacity(0));
        assertThrows(IllegalStateException.class, () -> stock.updateMaxCapacity(5));
    }

    // -------------------------------------------------------
    // Timeout & Disabled sample
    // -------------------------------------------------------

    @Test
    @Timeout(1)
    @Disabled("Future feature: auto-balancing stock movement")
    void futureFeatureTest() {
        // will implement later
    }
}
