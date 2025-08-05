package Evercare_CafeteriaApp.ServiceImplementation;

import Evercare_CafeteriaApp.DTO.AdminDtoPackage.DisplayAdminNameIdDTO;
import Evercare_CafeteriaApp.DTO.CustomerDtoPackage.CustomerSummaryDTO;
import Evercare_CafeteriaApp.DTO.ServerDtoPackage.ServerRegisterDTO;
import Evercare_CafeteriaApp.DTO.ServerDtoPackage.ServerSummaryDTO;
import Evercare_CafeteriaApp.Mapper.AdminMapper;
import Evercare_CafeteriaApp.Mapper.CustomerMapper;
import Evercare_CafeteriaApp.Mapper.ServerMapper;
import Evercare_CafeteriaApp.Model.Admin;
import Evercare_CafeteriaApp.Model.Customer;
import Evercare_CafeteriaApp.Model.Role;
import Evercare_CafeteriaApp.Model.Server;
import Evercare_CafeteriaApp.Model.Transaction;
import Evercare_CafeteriaApp.Repository.AdminRepoPackage.AdminRepository;
import Evercare_CafeteriaApp.Repository.CustomerRepoPackage.CustomerRepository;
import Evercare_CafeteriaApp.Repository.CustomerRepoPackage.EmailVerificationTokenRepository;
import Evercare_CafeteriaApp.Repository.PaymentRepoPackage.TransactionRepository;
import Evercare_CafeteriaApp.Repository.RoleRepository;
import Evercare_CafeteriaApp.Repository.ServiceRepoPackage.ServerRepository;
import Evercare_CafeteriaApp.Services.AdminService;
import Evercare_CafeteriaApp.Services.EmailVerificationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminServiceImpl implements AdminService {
    private final ServerRepository serverRepository;
    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;
    private final EmailVerificationService emailVerificationService;
    private final ServerMapper serverMapper;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final AdminRepository adminRepository;
    private final TransactionRepository transactionRepository;
    private final AdminMapper adminMapper;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;

    @Autowired
    public AdminServiceImpl(ServerRepository serverRepository, CustomerRepository customerRepository, CustomerMapper customerMapper, EmailVerificationService emailVerificationService, ServerMapper serverMapper, PasswordEncoder passwordEncoder, RoleRepository roleRepository, AdminRepository adminRepository, TransactionRepository transactionRepository, AdminMapper adminMapper, EmailVerificationTokenRepository emailVerificationTokenRepository) {
        this.serverRepository = serverRepository;
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
        this.emailVerificationService = emailVerificationService;
        this.serverMapper = serverMapper;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
        this.adminRepository = adminRepository;
        this.transactionRepository = transactionRepository;
        this.adminMapper = adminMapper;
        this.emailVerificationTokenRepository = emailVerificationTokenRepository;
    }

    public Admin findByEmail(String email) {
        return (Admin)this.adminRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RuntimeException("Admin not found"));
    }

    public Admin login(String email, String password) {
        Admin admin = (Admin)this.adminRepository.findByEmailIgnoreCase(email).orElseThrow(() -> new RuntimeException("Invalid email or password!"));

        Role adminRole = (Role)this.roleRepository.findByRoleName("ADMIN").orElseThrow(() -> new RuntimeException("Default role ADMIN not found!"));

        if (!this.passwordEncoder.matches(password, admin.getAdminPassword())) {
            if (admin.getAdminPassword().equals(password)) {
                admin.setAdminPassword(this.passwordEncoder.encode(password));
                this.adminRepository.save(admin);
            } else {
                throw new RuntimeException("Invalid email or password!");
            }
        }
        this.adminMapper.fromAdmin(admin);
        return admin;
    }

    public void logout(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    public Server registerServer(ServerRegisterDTO serverRegisterDTO) {
        if (this.serverRepository.existsByServerEmail(serverRegisterDTO.getServerEmail())) {
            throw new RuntimeException("Email already exists! Please use a different email.");
        }

        Role serverRole = (Role)this.roleRepository.findByRoleName("SERVER").orElseThrow(() -> new RuntimeException("Default role SERVER not found!"));
        Server server = this.serverMapper.toEntity(serverRegisterDTO);
        server.setServerPassword(this.passwordEncoder.encode(serverRegisterDTO.getServerPassword()));

        server.setRole(serverRole);

        server = (Server)this.serverRepository.save(server);

        return server;
    }

    public DisplayAdminNameIdDTO getAdminBasicInfoByEmail(String email) {
        Admin admin = (Admin)this.adminRepository.findByEmailIgnoreCase(email).orElseThrow(() -> new RuntimeException("Admin not found"));
        return new DisplayAdminNameIdDTO(admin.getAdminName(), admin.getAdminId());
    }

    public long getTotalCustomerCount() {
        return this.adminRepository.getTotalCustomerCount();
    }

    public long getTransactionCountForDate(LocalDate date) {
        return this.adminRepository.getTransactionCountForDate(date);
    }

    public long getTransactionCountForToday() {
        return getTransactionCountForDate(LocalDate.now());
    }

    public Boolean toggleStaffAccountBlock(Long id) {
        Customer customer = (Customer)this.customerRepository.findById(id).orElseThrow(() -> new RuntimeException("Invalid id!"));

        boolean currentlyBlocked = customer.isBlocked();
        boolean newBlockStatus = !currentlyBlocked;

        customer.setBlocked(newBlockStatus);

        if (!newBlockStatus) {
            customer.setLastActionTime(LocalDateTime.now());
        }

        this.customerRepository.save(customer);

        return Boolean.valueOf(customer.isBlocked());
    }

    public Boolean toggleServersAccountBlock(Long id) {
        Server server = (Server)this.serverRepository.findById(id).orElseThrow(() -> new RuntimeException("Invalid id!"));
        boolean currentlyBlocked = server.isServerBlocked();
        boolean newServerBlockStatus = !currentlyBlocked;

        server.setServerBlocked(newServerBlockStatus);

        this.serverRepository.save(server);

        return Boolean.valueOf(server.isServerBlocked());
    }

    public Page<CustomerSummaryDTO> findCustomersByIdOrName(String searchTerm, Pageable pageable) {
        return this.customerRepository.findCustomersByIdOrName(searchTerm, pageable);
    }

    public List<CustomerSummaryDTO> getAllBlockedCustomers() {
        return this.customerRepository.findAllBlockedCustomers();
    }

    public Page<ServerSummaryDTO> findServersByIdOrName(String searchTerm, Pageable pageable) {
        return this.serverRepository.findServersByIdOrName(searchTerm, pageable);
    }

    public List<ServerSummaryDTO> getAllBlockedServers() {
        return this.serverRepository.findAllBlockedServers();
    }

    public ServerMapper getServerMapper() {
        return this.serverMapper;
    }

    public ServerRepository getServerRepository() {
        return this.serverRepository;
    }

    public CustomerRepository getCustomerRepository() {
        return this.customerRepository;
    }

    public CustomerMapper getCustomerMapper() {
        return this.customerMapper;
    }

    public EmailVerificationService getEmailVerificationService() {
        return this.emailVerificationService;
    }

    public EmailVerificationTokenRepository getEmailVerificationTokenRepository() {
        return this.emailVerificationTokenRepository;
    }

    public List<Transaction> getTransactionsForPeriod(String periodType, LocalDate referenceDate, Integer year, Integer month, LocalDateTime endDate) {
        DateRangeResult dateRange = calculateDateRange(periodType, referenceDate, year, month, endDate);
        return this.transactionRepository.findByTransactionDateBetween(dateRange.startDateTime, dateRange.endDateTime);
    }

    public List<Transaction> getTransactionsForDay(LocalDate date) {
        return getTransactionsForPeriod("day", date, null, null, null);
    }

    public List<Transaction> getTransactionsForToday() {
        return getTransactionsForDay(LocalDate.now());
    }

    public List<Transaction> getTransactionsForWeek(LocalDate date) {
        return getTransactionsForPeriod("week", date, null, null, null);
    }

    public List<Transaction> getTransactionsForCurrentWeek() {
        return getTransactionsForWeek(LocalDate.now());
    }

    public List<Transaction> getTransactionsForMonth(int year, int month) {
        return getTransactionsForPeriod("month", null, Integer.valueOf(year), Integer.valueOf(month), null);
    }

    public List<Transaction> getTransactionsForCurrentMonth() {
        LocalDate now = LocalDate.now();
        return getTransactionsForMonth(now.getYear(), now.getMonthValue());
    }

    public List<Transaction> getTransactionsForYear(int year) {
        return getTransactionsForPeriod("year", null, Integer.valueOf(year), null, null);
    }

    public List<Transaction> getTransactionsForCurrentYear() {
        return getTransactionsForYear(LocalDate.now().getYear());
    }

    public List<Transaction> getTransactionsForDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return getTransactionsForPeriod("custom", startDate.toLocalDate(), null, null, endDate);
    }

    public Page<Transaction> getTransactionsForPeriodPaginated(String periodType, LocalDate referenceDate, Integer year, Integer month, LocalDateTime endDate, Pageable pageable) {
        DateRangeResult dateRange = calculateDateRange(periodType, referenceDate, year, month, endDate);
        return this.transactionRepository.findByTransactionDateBetween(dateRange.startDateTime, dateRange.endDateTime, pageable);
    }

    public Page<Transaction> getTransactionsForDayPaginated(LocalDate date, Pageable pageable) {
        return getTransactionsForPeriodPaginated("day", date, null, null, null, pageable);
    }

    public Page<Transaction> getTransactionsForTodayPaginated(Pageable pageable) {
        return getTransactionsForDayPaginated(LocalDate.now(), pageable);
    }

    public Page<Transaction> getTransactionsForWeekPaginated(LocalDate date, Pageable pageable) {
        return getTransactionsForPeriodPaginated("week", date, null, null, null, pageable);
    }

    public Page<Transaction> getTransactionsForCurrentWeekPaginated(Pageable pageable) {
        return getTransactionsForWeekPaginated(LocalDate.now(), pageable);
    }

    public Page<Transaction> getTransactionsForMonthPaginated(int year, int month, Pageable pageable) {
        return getTransactionsForPeriodPaginated("month", null, Integer.valueOf(year), Integer.valueOf(month), null, pageable);
    }

    public Page<Transaction> getTransactionsForCurrentMonthPaginated(Pageable pageable) {
        LocalDate now = LocalDate.now();
        return getTransactionsForMonthPaginated(now.getYear(), now.getMonthValue(), pageable);
    }

    public Page<Transaction> getTransactionsForYearPaginated(int year, Pageable pageable) {
        return getTransactionsForPeriodPaginated("year", null, Integer.valueOf(year), null, null, pageable);
    }

    public Page<Transaction> getTransactionsForCurrentYearPaginated(Pageable pageable) {
        return getTransactionsForYearPaginated(LocalDate.now().getYear(), pageable);
    }

    public Page<Transaction> getTransactionsForDateRangePaginated(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        return getTransactionsForPeriodPaginated("custom", startDate.toLocalDate(), null, null, endDate, pageable);
    }

    private DateRangeResult calculateDateRange(String periodType, LocalDate referenceDate, Integer year, Integer month, LocalDateTime endDate) {
        LocalDateTime startDateTime;
        LocalDateTime endDateTime;
        LocalDate startOfWeek;
        LocalDate endOfWeek;
        int yearValue;

        if (referenceDate == null) {
            referenceDate = LocalDate.now();
        }

        switch (periodType.toLowerCase()) {
            case "day":
                startDateTime = referenceDate.atTime(LocalTime.MIN);
                endDateTime = referenceDate.atTime(LocalTime.MAX);
                return new DateRangeResult(startDateTime, endDateTime);

            case "week":
                startOfWeek = referenceDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                startDateTime = startOfWeek.atTime(LocalTime.MIN);
                endOfWeek = startOfWeek.plusDays(6L);
                endDateTime = endOfWeek.atTime(LocalTime.MAX);
                return new DateRangeResult(startDateTime, endDateTime);

            case "month":
                if (year != null && month != null) {
                    LocalDate startOfMonth = LocalDate.of(year.intValue(), month.intValue(), 1);
                    startDateTime = startOfMonth.atTime(LocalTime.MIN);
                    LocalDate endOfMonth = startOfMonth.with(TemporalAdjusters.lastDayOfMonth());
                    endDateTime = endOfMonth.atTime(LocalTime.MAX);
                } else {
                    LocalDate startOfMonth = referenceDate.withDayOfMonth(1);
                    startDateTime = startOfMonth.atTime(LocalTime.MIN);
                    LocalDate endOfMonth = referenceDate.with(TemporalAdjusters.lastDayOfMonth());
                    endDateTime = endOfMonth.atTime(LocalTime.MAX);
                }
                return new DateRangeResult(startDateTime, endDateTime);

            case "year":
                yearValue = (year != null) ? year.intValue() : referenceDate.getYear();
                startDateTime = LocalDate.of(yearValue, 1, 1).atTime(LocalTime.MIN);
                endDateTime = LocalDate.of(yearValue, 12, 31).atTime(LocalTime.MAX);
                return new DateRangeResult(startDateTime, endDateTime);

            case "custom":
                startDateTime = referenceDate.atTime(LocalTime.MIN);
                endDateTime = (endDate != null) ? endDate : referenceDate.atTime(LocalTime.MAX);
                return new DateRangeResult(startDateTime, endDateTime);
        }
        throw new IllegalArgumentException("Invalid period type: " + periodType);
    }

    private static class DateRangeResult {
        private final LocalDateTime startDateTime;
        private final LocalDateTime endDateTime;

        public DateRangeResult(LocalDateTime startDateTime, LocalDateTime endDateTime) {
            this.startDateTime = startDateTime;
            this.endDateTime = endDateTime;
        }
    }
}