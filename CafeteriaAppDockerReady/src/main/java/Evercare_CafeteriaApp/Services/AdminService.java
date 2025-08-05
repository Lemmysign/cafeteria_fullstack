package Evercare_CafeteriaApp.Services;

import Evercare_CafeteriaApp.DTO.AdminDtoPackage.DisplayAdminNameIdDTO;
import Evercare_CafeteriaApp.DTO.CustomerDtoPackage.CustomerSummaryDTO;
import Evercare_CafeteriaApp.DTO.ServerDtoPackage.ServerRegisterDTO;
import Evercare_CafeteriaApp.DTO.ServerDtoPackage.ServerSummaryDTO;
import Evercare_CafeteriaApp.Mapper.CustomerMapper;
import Evercare_CafeteriaApp.Mapper.ServerMapper;
import Evercare_CafeteriaApp.Model.Admin;
import Evercare_CafeteriaApp.Model.Server;
import Evercare_CafeteriaApp.Model.Transaction;
import Evercare_CafeteriaApp.Repository.CustomerRepoPackage.CustomerRepository;
import Evercare_CafeteriaApp.Repository.CustomerRepoPackage.EmailVerificationTokenRepository;
import Evercare_CafeteriaApp.Repository.ServiceRepoPackage.ServerRepository;
import Evercare_CafeteriaApp.Services.EmailVerificationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AdminService {

    // Authentication methods
    Admin login(String email, String password);

    void logout(HttpServletRequest request, HttpServletResponse response);

    Admin findByEmail(String email);

    // Admin information methods
    DisplayAdminNameIdDTO getAdminBasicInfoByEmail(String email);

    // Server management methods
    Server registerServer(ServerRegisterDTO serverRegisterDTO);

    Boolean toggleServersAccountBlock(Long id);

    Page<ServerSummaryDTO> findServersByIdOrName(String searchTerm, Pageable pageable);

    List<ServerSummaryDTO> getAllBlockedServers();

    // Customer management methods
    Boolean toggleStaffAccountBlock(Long id);

    Page<CustomerSummaryDTO> findCustomersByIdOrName(String searchTerm, Pageable pageable);

    List<CustomerSummaryDTO> getAllBlockedCustomers();

    long getTotalCustomerCount();

    // Transaction count methods
    long getTransactionCountForDate(LocalDate date);

    long getTransactionCountForToday();

    // Transaction retrieval methods (non-paginated)
    List<Transaction> getTransactionsForPeriod(String periodType, LocalDate referenceDate, Integer year, Integer month, LocalDateTime endDate);

    List<Transaction> getTransactionsForDay(LocalDate date);

    List<Transaction> getTransactionsForToday();

    List<Transaction> getTransactionsForWeek(LocalDate date);

    List<Transaction> getTransactionsForCurrentWeek();

    List<Transaction> getTransactionsForMonth(int year, int month);

    List<Transaction> getTransactionsForCurrentMonth();

    List<Transaction> getTransactionsForYear(int year);

    List<Transaction> getTransactionsForCurrentYear();

    List<Transaction> getTransactionsForDateRange(LocalDateTime startDate, LocalDateTime endDate);

    // Transaction retrieval methods (paginated)
    Page<Transaction> getTransactionsForPeriodPaginated(String periodType, LocalDate referenceDate, Integer year, Integer month, LocalDateTime endDate, Pageable pageable);

    Page<Transaction> getTransactionsForDayPaginated(LocalDate date, Pageable pageable);

    Page<Transaction> getTransactionsForTodayPaginated(Pageable pageable);

    Page<Transaction> getTransactionsForWeekPaginated(LocalDate date, Pageable pageable);

    Page<Transaction> getTransactionsForCurrentWeekPaginated(Pageable pageable);

    Page<Transaction> getTransactionsForMonthPaginated(int year, int month, Pageable pageable);

    Page<Transaction> getTransactionsForCurrentMonthPaginated(Pageable pageable);

    Page<Transaction> getTransactionsForYearPaginated(int year, Pageable pageable);

    Page<Transaction> getTransactionsForCurrentYearPaginated(Pageable pageable);

    Page<Transaction> getTransactionsForDateRangePaginated(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    // Getter methods for dependencies (if needed for testing or other purposes)
    ServerMapper getServerMapper();

    ServerRepository getServerRepository();

    CustomerRepository getCustomerRepository();

    CustomerMapper getCustomerMapper();

    EmailVerificationService getEmailVerificationService();

    EmailVerificationTokenRepository getEmailVerificationTokenRepository();
}