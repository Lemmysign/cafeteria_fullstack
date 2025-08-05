package Evercare_CafeteriaApp.Repository.PaymentRepoPackage;

import Evercare_CafeteriaApp.Model.TransferHistory;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransferHistoryRepository extends JpaRepository<TransferHistory, Long> {


    Optional<TransferHistory>findById(Long id);
}