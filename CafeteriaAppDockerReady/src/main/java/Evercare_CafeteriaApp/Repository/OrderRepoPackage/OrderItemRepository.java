package Evercare_CafeteriaApp.Repository.OrderRepoPackage;

import Evercare_CafeteriaApp.Model.OrderItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    /**
     * Finds all order items associated with a specific order ID.
     *
     * @param orderId The ID of the order.
     * @return A list of OrderItem entities belonging to the specified order.
     */
    List<OrderItem> findByOrderId(Long orderId);
}