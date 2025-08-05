package Evercare_CafeteriaApp.Repository.OrderRepoPackage;

import Evercare_CafeteriaApp.Model.OrderStatus;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderStatusRepository extends JpaRepository<OrderStatus, Long> {

    /**
     * Finds an OrderStatus by its status type string.
     *
     * @param statusType The status type string to search for.
     * @return An Optional containing the OrderStatus if found, or empty otherwise.
     */
    Optional<OrderStatus> findByStatusType(String statusType);


}