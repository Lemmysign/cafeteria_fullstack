package Evercare_CafeteriaApp.Repository.PaymentRepoPackage;

import Evercare_CafeteriaApp.Model.Transaction;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {


    Optional<Transaction> findByDescriptionContaining(String description);


    List<Transaction> findByTransactionDateBetween(LocalDateTime startDate, LocalDateTime endDate);


    Page<Transaction> findByTransactionDateBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
}