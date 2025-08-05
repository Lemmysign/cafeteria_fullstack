package Evercare_CafeteriaApp.Mapper;

import Evercare_CafeteriaApp.DTO.PaymentDtoPackage.TransactionDTO;
import Evercare_CafeteriaApp.Model.Transaction;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    @Mapping(target = "customerId", source = "customer.id")
    TransactionDTO fromTransaction(Transaction transaction); // Removed 'param'

    @Mapping(target = "customer.id", source = "customerId")
    Transaction fromTransactionDTO(TransactionDTO transactionDTO); // Removed 'param'

    List<TransactionDTO> fromTransactions(List<Transaction> transactionList); // Removed 'param' and renamed for clarity

    List<Transaction> fromTransactionDTOs(List<TransactionDTO> transactionDTOList); // Removed 'param' and renamed for clarity
}