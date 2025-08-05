package Evercare_CafeteriaApp.Repository.PaymentRepoPackage;

import Evercare_CafeteriaApp.Model.Customer;
import Evercare_CafeteriaApp.Model.PaymentStatus;
import Evercare_CafeteriaApp.Model.PaymentTransaction;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {

    /**
     * Finds a PaymentTransaction by its unique reference string.
     *
     * @param reference The reference string of the payment transaction to find.
     * @return An Optional containing the PaymentTransaction if found, or empty otherwise.
     */
    Optional<PaymentTransaction> findByReference(String reference);

    /**
     * Finds all PaymentTransactions associated with a specific customer.
     *
     * @param customer The Customer entity for whom to find transactions.
     * @return A list of PaymentTransaction entities for the given customer.
     */
    List<PaymentTransaction> findByCustomer(Customer customer);

    /**
     * Finds all PaymentTransactions associated with a specific customer, ordered by creation date in descending order.
     *
     * @param customer The Customer entity for whom to find transactions.
     * @return A list of PaymentTransaction entities for the given customer, sorted by createdAt in descending order.
     */
    List<PaymentTransaction> findByCustomerOrderByCreatedAtDesc(Customer customer);

    @Query("SELECT COUNT(p) FROM PaymentTransaction p WHERE p.reference = :reference AND p.status = :status")
    Long countByReferenceAndStatus(@Param("reference") String reference, @Param("status") PaymentStatus status);


}