package Evercare_CafeteriaApp.Repository.OrderRepoPackage;

import Evercare_CafeteriaApp.Model.Customer;
import Evercare_CafeteriaApp.Model.Order;
import Evercare_CafeteriaApp.Model.OrderStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Finds all orders placed by a specific customer ID.
     *
     * @param customerId The ID of the customer.
     * @return A list of orders for the given customer ID.
     */
    List<Order> findByCustomerId(Long customerId);

    /**
     * Finds an order by its ID and the ID of the customer who placed it.
     *
     * @param orderId The ID of the order.
     * @param customerId The ID of the customer.
     * @return An Optional containing the order if found, or empty otherwise.
     */
    Optional<Order> findByOrderIdAndCustomerId(Long orderId, Long customerId);

    /**
     * Finds a paginated list of orders for a specific customer, ordered by order date in descending order.
     *
     * @param customerId The ID of the customer.
     * @param pageable Pagination information.
     * @return A Page of orders for the given customer.
     */
    Page<Order> findByCustomerIdOrderByOrderDateDesc(Long customerId, Pageable pageable);

    /**
     * Finds a list of orders for a specific customer, ordered by order date in descending order.
     *
     * @param customer The Customer entity.
     * @return A list of orders for the given customer.
     */
    List<Order> findByCustomerOrderByOrderDateDesc(Customer customer);

    /**
     * Finds a list of orders for a specific customer and with a specific order status.
     *
     * @param customer The Customer entity.
     * @param orderStatus The status of the orders to find.
     * @return A list of orders matching the customer and status.
     */
    List<Order> findByCustomerAndOrderStatus(Customer customer, OrderStatus orderStatus);

    /**
     * Finds a list of orders that were cancelled before a specific date and have a given order status.
     * This query might imply a scenario where 'cancelledAt' is only set if the status is CANCELLED.
     *
     * @param cancelledBefore The LocalDateTime before which the order was cancelled.
     * @param orderStatus The status of the orders.
     * @return A list of orders matching the criteria.
     */
    List<Order> findByCancelledAtBeforeAndOrderStatus(LocalDateTime cancelledBefore, OrderStatus orderStatus);

    /**
     * Finds a list of orders for a specific customer and with a specific order status,
     * eagerly fetching their order items.
     *
     * @param customer The Customer entity.
     * @param status The status of the orders to find.
     * @return A list of orders with their items loaded.
     */
    @Query("SELECT o FROM Order o JOIN FETCH o.orderItems WHERE o.customer = :customer AND o.orderStatus = :status")
    List<Order> findByCustomerAndOrderStatusWithItems(@Param("customer") Customer customer, @Param("status") OrderStatus status);

    /**
     * Retrieves the total count of orders placed today using a native SQL query.
     * Note: 'CURRENT_DATE' is database-specific SQL function.
     *
     * @return The total number of orders placed today.
     */
    @Query(value = """
    SELECT COUNT(*)FROM orders o
    JOIN order_status os ON o.order_status_id = os.id
    WHERE DATE(o.order_date) = CURRENT_DATE
      AND os.status_type != 'CANCELLED'
""", nativeQuery = true)
    Long getTotalOrdersToday();

    /**
     * Retrieves the total count of orders that have been served today using a native SQL query.
     * Note: 'CURRENT_DATE' is database-specific SQL function.
     *
     * @return The total number of orders served today.
     */
    @Query(value = "SELECT COUNT(*) FROM orders WHERE DATE(served_at) = CURRENT_DATE", nativeQuery = true)
    Long getTotalServedOrdersToday();
}