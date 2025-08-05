package Evercare_CafeteriaApp.Repository.CustomerRepoPackage;

import Evercare_CafeteriaApp.DTO.CustomerDtoPackage.CustomerSummaryDTO;
import Evercare_CafeteriaApp.Model.Customer;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * Finds a Customer by their email, ignoring case.
     *
     * @param email The email address to search for.
     * @return An Optional containing the Customer if found, or empty otherwise.
     */
    @Query("SELECT c FROM Customer c WHERE LOWER(c.email) = LOWER(:email)")
    Optional<Customer> findByEmailIgnoreCase(@Param("email") String email);

    /**
     * Checks if a customer exists with the given email address.
     *
     * @param email The email address to check.
     * @return true if a customer with the email exists, false otherwise.
     */
    boolean existsByEmail(@Param("email") String email);

    /**
     * Retrieves a list of all customers who are not locked.
     *
     * @return A list of unlocked Customer entities.
     */
    @Query("SELECT c FROM Customer c WHERE c.isLocked = false")
    List<Customer> findAllUnlockedCustomers();

    /**
     * Retrieves a list of all customers who are not locked.
     * This is a duplicate of findAllUnlockedCustomers, consider consolidating.
     *
     * @return A list of Customer entities where isLocked is false.
     */
    @Query("SELECT c FROM Customer c WHERE c.isLocked = false ")
    List<Customer> findAllByLockedFalse();

    /**
     * Deletes a customer by their email address.
     *
     * @param email The email address of the customer to delete.
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM Customer c WHERE c.email = :email")
    void deleteByEmail(@Param("email") String email);

    /**
     * Finds customers by their ID or name, with support for pagination.
     * The search is case-insensitive for the name and exact for the ID (as string).
     * If searchTerm is null or empty, all customers are returned.
     *
     * @param searchTerm The term to search for (customer ID as string or part of customer name).
     * @param pageable   Pagination information.
     * @return A Page of CustomerSummaryDTOs matching the search criteria.
     */
    @Query("SELECT new Evercare_CafeteriaApp.DTO.CustomerDtoPackage.CustomerSummaryDTO(c.id, c.name, c.balance, c.isBlocked) " +
            "FROM Customer c WHERE (:searchTerm IS NULL OR :searchTerm = '') OR " +
            "CAST(c.id AS string) = :searchTerm OR " +
            "LOWER(c.name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<CustomerSummaryDTO> findCustomersByIdOrName(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Retrieves a list of all blocked customers as CustomerSummaryDTOs.
     *
     * @return A list of CustomerSummaryDTOs for blocked customers.
     */
    @Query("SELECT new Evercare_CafeteriaApp.DTO.CustomerDtoPackage.CustomerSummaryDTO(c.id, c.name, c.balance, c.isBlocked) " +
            "FROM Customer c WHERE c.isBlocked = true")
    List<CustomerSummaryDTO> findAllBlockedCustomers();

    /**
     * Retrieves a paginated list of all blocked customers as a map.
     *
     * @param pageable Pagination information.
     * @return A Page of Objects (maps) representing blocked customers.
     */
    @Query("SELECT new map(c.id as id, c.name as name, c.balance as balance, c.isBlocked as blocked) " +
            "FROM Customer c WHERE c.isBlocked = true")
    Page<Object> findAllBlockedCustomersPaginated(Pageable pageable);
}