package Evercare_CafeteriaApp.Repository.AdminRepoPackage;

import Evercare_CafeteriaApp.Model.Admin;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {

    /**
     * Finds an Admin by their email, ignoring case.
     * @param email The email to search for.
     * @return An Optional containing the Admin if found, or empty otherwise.
     */
    @Query("SELECT a FROM Admin a WHERE LOWER(a.adminEmail) = LOWER(:email)")
    Optional<Admin> findByEmailIgnoreCase(@Param("email") String email);

    /**
     * Retrieves the total count of all customers.
     * Assumes a 'Customer' entity exists in the same application context.
     * @return The total number of customers.
     */
    @Query("SELECT COUNT(c) FROM Customer c")
    long getTotalCustomerCount();

    /**
     * Retrieves the count of transactions for a specific date.
     * Assumes a 'Transaction' entity exists with a 'transactionDate' field.
     * @param date The specific date for which to count transactions.
     * @return The number of transactions on the given date.
     */
    @Query("SELECT COUNT(t) FROM Transaction t WHERE CAST(t.transactionDate AS date) = :date")
    long getTransactionCountForDate(@Param("date") LocalDate date);
}