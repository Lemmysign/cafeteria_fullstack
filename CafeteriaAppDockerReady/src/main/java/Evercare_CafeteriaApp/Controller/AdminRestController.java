package Evercare_CafeteriaApp.Controller;

import Evercare_CafeteriaApp.DTO.CustomerDtoPackage.CustomerSummaryDTO;
import Evercare_CafeteriaApp.DTO.CustomerDtoPackage.PagedResponse;
import Evercare_CafeteriaApp.DTO.PaymentDtoPackage.TransactionDTO;
import Evercare_CafeteriaApp.DTO.ServerDtoPackage.ServerRegisterDTO;
import Evercare_CafeteriaApp.DTO.ServerDtoPackage.ServerSummaryDTO;
import Evercare_CafeteriaApp.Mapper.TransactionMapper;
import Evercare_CafeteriaApp.Model.Admin;
import Evercare_CafeteriaApp.Model.Server;
import Evercare_CafeteriaApp.Model.Transaction;
import Evercare_CafeteriaApp.ServiceImplementation.CSVGenerator;
import Evercare_CafeteriaApp.Services.AdminService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType; // Import MediaType
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody; // Import RequestBody
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminRestController {

    private final AdminService adminService;
    private final TransactionMapper transactionMapper;
    private final CSVGenerator csvGenerator;

    // @Autowired is redundant on constructor since Spring 4.3 if there's only one constructor
    public AdminRestController(AdminService adminService, TransactionMapper transactionMapper, CSVGenerator csvGenerator) {
        this.adminService = adminService;
        this.transactionMapper = transactionMapper;
        this.csvGenerator = csvGenerator;
    }

    //Admin Authentication

    /**
     * Handles admin login. Invalidates any existing session, authenticates the admin,
     * and creates a new session storing admin details.
     *
     * @param email The admin's email.
     * @param password The admin's password.
     * @param request HttpServletRequest to manage sessions.
     * @return ResponseEntity with admin details on success, or an error message on failure.
     */
    @PostMapping("/adminLogin")
    public ResponseEntity<Map<String, Object>> login(@RequestParam String email, @RequestParam String password, HttpServletRequest request) {
        try {
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }

            Admin admin = this.adminService.login(email, password);

            HttpSession newSession = request.getSession(true);
            newSession.setAttribute("adminId", admin.getAdminId());
            newSession.setAttribute("adminEmail", admin.getAdminEmail());

            Map<String, Object> response = new HashMap<>();
            response.put("name", admin.getAdminName());
            response.put("id", admin.getAdminId());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Retrieves details of the currently logged-in admin.
     *
     * @param request HttpServletRequest to access session information.
     * @return ResponseEntity with admin details if logged in, or unauthorized status.
     */
    @GetMapping("/adminDetails")
    public ResponseEntity<?> getCurrentAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("adminEmail") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
        }

        String email = (String) session.getAttribute("adminEmail");
        // String sessionToken = (String) session.getAttribute("sessionToken"); // sessionToken is not set in login method

        try {
            Admin admin = this.adminService.findByEmail(email);
            Map<String, Object> response = new HashMap<>();
            response.put("id", admin.getAdminId());
            response.put("name", admin.getAdminName());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Handles admin logout. Invalidates the current session and clears the JSESSIONID cookie.
     *
     * @param request HttpServletRequest to invalidate session.
     * @param response HttpServletResponse to clear cookies.
     * @return ResponseEntity with a success message.
     */
    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        // Clear the JSESSIONID cookie
        response.setHeader(HttpHeaders.SET_COOKIE, "JSESSIONID=; Path=/; HttpOnly; Max-Age=0");

        return ResponseEntity.ok("Logged out successfully.");
    }

    //Customer and Server Management

    /**
     * Retrieves the total count of customers.
     *
     * @return ResponseEntity with the total customer count.
     */
    @GetMapping("/totalCustomerCount")
    public ResponseEntity<Long> getTotalCustomerCount() {
        long count = this.adminService.getTotalCustomerCount();
        return ResponseEntity.ok(count); // Auto-boxing handles Long.valueOf(count)
    }

    /**
     * Registers a new server account.
     *
     * @param serverRegisterDTO DTO containing server registration details.
     * @param request HttpServletRequest to manage sessions.
     * @return ResponseEntity with a success message.
     */
    @PostMapping("/registerServer")
    public ResponseEntity<String> registerServer(@RequestBody ServerRegisterDTO serverRegisterDTO, HttpServletRequest request) {
        Server registeredServer = this.adminService.registerServer(serverRegisterDTO);

        HttpSession existingSession = request.getSession(false);
        if (existingSession != null) {
            existingSession.invalidate(); // Invalidate existing session if any
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("serverEmail", registeredServer.getServerEmail());

        return ResponseEntity.ok("Server registered successfully: " + registeredServer.getServerEmail());
    }

    /**
     * Toggles the block status of a staff (customer) account.
     *
     * @param id The ID of the staff/customer account.
     * @return ResponseEntity with the new block status and a message.
     */
    @PutMapping("/{id}/toggle-block-staff")
    public ResponseEntity<Map<String, Object>> toggleCustomerBlock(@PathVariable Long id) {
        boolean isBlocked = this.adminService.toggleStaffAccountBlock(id); // booleanValue() is redundant

        Map<String, Object> response = new HashMap<>();
        response.put("isBlocked", isBlocked); // Boolean.valueOf(isBlocked) is redundant
        response.put("message", isBlocked ? "account blocked" : "account unblocked");

        return ResponseEntity.ok(response);
    }

    /**
     * Toggles the block status of a server account.
     *
     * @param id The ID of the server account.
     * @return ResponseEntity with the new block status and a message.
     */
    @PutMapping("/{id}/toggle-block-server")
    public ResponseEntity<Map<String, Object>> toggleServersAccountBlock(@PathVariable Long id) {
        boolean isBlocked = this.adminService.toggleServersAccountBlock(id); // booleanValue() is redundant

        Map<String, Object> response = new HashMap<>();
        response.put("isBlocked", isBlocked); // Boolean.valueOf(isBlocked) is redundant
        response.put("message", isBlocked ? "account blocked" : "account unblocked");
        return ResponseEntity.ok(response);
    }

    /**
     * Searches for staff (customer) accounts by ID or name with pagination and sorting.
     *
     * @param search Optional search term for ID or name.
     * @param page Page number (default: 0).
     * @param size Number of items per page (default: 10).
     * @param sortBy Property to sort by (default: "name").
     * @param direction Sort direction (ASC or DESC, default: "ASC").
     * @return PagedResponse containing CustomerSummaryDTOs.
     */
    @GetMapping("/staffSearch")
    public ResponseEntity<PagedResponse<CustomerSummaryDTO>> searchCustomers(
            @RequestParam(required = false, defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "ASC") String direction) {

        Sort.Direction sortDirection = Sort.Direction.fromString(direction.toUpperCase());
        Pageable pageRequest = PageRequest.of(page, size, sortDirection, sortBy); // Simplified creation

        Page<CustomerSummaryDTO> customersPage = this.adminService.findCustomersByIdOrName(search, pageRequest);

        PagedResponse<CustomerSummaryDTO> response = new PagedResponse<>(
                customersPage.getContent(),
                customersPage.getNumber(),
                customersPage.getSize(),
                customersPage.getTotalElements(),
                customersPage.getTotalPages(),
                customersPage.isLast(),
                customersPage.isFirst()
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves a list of all blocked customer accounts.
     *
     * @return ResponseEntity with a list of CustomerSummaryDTOs.
     */
    @GetMapping("/findBlockedStaff")
    public ResponseEntity<List<CustomerSummaryDTO>> getAllBlockedCustomers() {
        List<CustomerSummaryDTO> blockedCustomers = this.adminService.getAllBlockedCustomers();
        return ResponseEntity.ok(blockedCustomers);
    }

    /**
     * Searches for server accounts by ID or name with pagination and sorting.
     *
     * @param search Optional search term for ID or name.
     * @param page Page number (default: 0).
     * @param size Number of items per page (default: 10).
     * @param sortBy Property to sort by (default: "name").
     * @param direction Sort direction (ASC or DESC, default: "ASC").
     * @return PagedResponse containing ServerSummaryDTOs.
     */
    @GetMapping("/serverSearch")
    public ResponseEntity<PagedResponse<ServerSummaryDTO>> searchServers(
            @RequestParam(required = false, defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "ASC") String direction) {

        String entitySortBy = mapSortProperty(sortBy); // Map front-end sort property to entity property

        Sort.Direction sortDirection = Sort.Direction.fromString(direction.toUpperCase());
        Pageable pageRequest = PageRequest.of(page, size, sortDirection, entitySortBy);

        Page<ServerSummaryDTO> serversPage = this.adminService.findServersByIdOrName(search, pageRequest);

        PagedResponse<ServerSummaryDTO> response = new PagedResponse<>(
                serversPage.getContent(),
                serversPage.getNumber(),
                serversPage.getSize(),
                serversPage.getTotalElements(),
                serversPage.getTotalPages(),
                serversPage.isLast(),
                serversPage.isFirst()
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Maps frontend sort properties to backend entity properties for server search.
     * This prevents exposing internal database column names directly.
     *
     * @param sortBy The sort property from the frontend.
     * @return The corresponding entity property name.
     */
    private String mapSortProperty(String sortBy) {
        if (sortBy == null) {
            return "serverId"; // Default sort property
        }

        // Use a switch expression (Java 14+) or traditional switch for clarity
        return switch (sortBy.toLowerCase()) {
            case "id" -> "serverId";
            case "name" -> "serverName";
            case "blocked" -> "isBlocked";
            default -> "serverId"; // Fallback to a default safe property
        };
    }

    /**
     * Retrieves a list of all blocked server accounts.
     *
     * @return ResponseEntity with a list of ServerSummaryDTOs.
     */
    @GetMapping("/findBlockedServers")
    public ResponseEntity<List<ServerSummaryDTO>> getAllBlockedServers() {
        List<ServerSummaryDTO> blockedServers = this.adminService.getAllBlockedServers();
        return ResponseEntity.ok(blockedServers);
    }

    //Transaction Reporting


    /**
     * Returns the count of transactions for a specific date or for today if no date is provided.
     *
     * @param date Optional date to get transaction count for.
     * @return The number of transactions.
     */
    @GetMapping("/transaction-daily-count")
    public long getTransactionCountForDate(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date != null) {
            return this.adminService.getTransactionCountForDate(date);
        }
        return this.adminService.getTransactionCountForToday();
    }

    /**
     * Retrieves daily transactions, optionally paginated.
     *
     * @param page The page number (default: 0).
     * @param size The number of items per page (default: 20).
     * @param paginated Boolean to indicate if results should be paginated (default: false).
     * @return ResponseEntity with a list of TransactionDTOs or a PaginatedResponse of TransactionDTOs.
     */
    @GetMapping("/daily")
    public ResponseEntity<?> getDailyTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "false") boolean paginated) {

        if (paginated) {
            Pageable pageRequest = PageRequest.of(page, size);
            Page<Transaction> transactionPage = this.adminService.getTransactionsForTodayPaginated(pageRequest);
            Page<TransactionDTO> dtoPage = transactionPage.map(this.transactionMapper::fromTransaction); // Objects.requireNonNull is redundant
            return ResponseEntity.ok(new PagedResponse<>(dtoPage.getContent(), dtoPage.getNumber(), dtoPage.getSize(), dtoPage.getTotalElements(), dtoPage.getTotalPages(), dtoPage.isLast(), dtoPage.isFirst()));
        }

        List<Transaction> transactions = this.adminService.getTransactionsForToday();
        return ResponseEntity.ok(this.transactionMapper.fromTransactions(transactions));
    }

    /**
     * Retrieves transactions for a specific day, optionally paginated.
     *
     * @param date The date for which to retrieve transactions.
     * @param page The page number (default: 0).
     * @param size The number of items per page (default: 20).
     * @param paginated Boolean to indicate if results should be paginated (default: false).
     * @return ResponseEntity with a list of TransactionDTOs or a PaginatedResponse of TransactionDTOs.
     */
    @GetMapping("/daily/{date}")
    public ResponseEntity<?> getDailyTransactions(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "false") boolean paginated) {

        if (paginated) {
            Pageable pageRequest = PageRequest.of(page, size);
            Page<Transaction> transactionPage = this.adminService.getTransactionsForDayPaginated(date, pageRequest);
            Page<TransactionDTO> dtoPage = transactionPage.map(this.transactionMapper::fromTransaction);
            return ResponseEntity.ok(new PagedResponse<>(dtoPage.getContent(), dtoPage.getNumber(), dtoPage.getSize(), dtoPage.getTotalElements(), dtoPage.getTotalPages(), dtoPage.isLast(), dtoPage.isFirst()));
        }
        List<Transaction> transactions = this.adminService.getTransactionsForDay(date);
        return ResponseEntity.ok(this.transactionMapper.fromTransactions(transactions));
    }

    /**
     * Retrieves transactions for the current week, optionally paginated.
     *
     * @param page The page number (default: 0).
     * @param size The number of items per page (default: 20).
     * @param paginated Boolean to indicate if results should be paginated (default: false).
     * @return ResponseEntity with a list of TransactionDTOs or a PaginatedResponse of TransactionDTOs.
     */
    @GetMapping("/weekly")
    public ResponseEntity<?> getWeeklyTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "false") boolean paginated) {

        if (paginated) {
            Pageable pageRequest = PageRequest.of(page, size);
            Page<Transaction> transactionPage = this.adminService.getTransactionsForCurrentWeekPaginated(pageRequest);
            Page<TransactionDTO> dtoPage = transactionPage.map(this.transactionMapper::fromTransaction);
            return ResponseEntity.ok(new PagedResponse<>(dtoPage.getContent(), dtoPage.getNumber(), dtoPage.getSize(), dtoPage.getTotalElements(), dtoPage.getTotalPages(), dtoPage.isLast(), dtoPage.isFirst()));
        }
        List<Transaction> transactions = this.adminService.getTransactionsForCurrentWeek();
        return ResponseEntity.ok(this.transactionMapper.fromTransactions(transactions));
    }

    /**
     * Retrieves transactions for a specific week based on a given date, optionally paginated.
     *
     * @param date A date within the week for which to retrieve transactions.
     * @param page The page number (default: 0).
     * @param size The number of items per page (default: 20).
     * @param paginated Boolean to indicate if results should be paginated (default: false).
     * @return ResponseEntity with a list of TransactionDTOs or a PaginatedResponse of TransactionDTOs.
     */
    @GetMapping("/weekly/{date}")
    public ResponseEntity<?> getWeeklyTransactions(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "false") boolean paginated) {

        if (paginated) {
            Pageable pageRequest = PageRequest.of(page, size);
            Page<Transaction> transactionPage = this.adminService.getTransactionsForWeekPaginated(date, pageRequest);
            Page<TransactionDTO> dtoPage = transactionPage.map(this.transactionMapper::fromTransaction);
            return ResponseEntity.ok(new PagedResponse<>(dtoPage.getContent(), dtoPage.getNumber(), dtoPage.getSize(), dtoPage.getTotalElements(), dtoPage.getTotalPages(), dtoPage.isLast(), dtoPage.isFirst()));
        }
        List<Transaction> transactions = this.adminService.getTransactionsForWeek(date);
        return ResponseEntity.ok(this.transactionMapper.fromTransactions(transactions));
    }

    /**
     * Retrieves transactions for the current month, optionally paginated.
     *
     * @param page The page number (default: 0).
     * @param size The number of items per page (default: 20).
     * @param paginated Boolean to indicate if results should be paginated (default: false).
     * @return ResponseEntity with a list of TransactionDTOs or a PaginatedResponse of TransactionDTOs.
     */
    @GetMapping("/monthly")
    public ResponseEntity<?> getMonthlyTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "false") boolean paginated) {

        if (paginated) {
            Pageable pageRequest = PageRequest.of(page, size);
            Page<Transaction> transactionPage = this.adminService.getTransactionsForCurrentMonthPaginated(pageRequest);
            Page<TransactionDTO> dtoPage = transactionPage.map(this.transactionMapper::fromTransaction);
            return ResponseEntity.ok(new PagedResponse<>(dtoPage.getContent(), dtoPage.getNumber(), dtoPage.getSize(), dtoPage.getTotalElements(), dtoPage.getTotalPages(), dtoPage.isLast(), dtoPage.isFirst()));
        }
        List<Transaction> transactions = this.adminService.getTransactionsForCurrentMonth();
        return ResponseEntity.ok(this.transactionMapper.fromTransactions(transactions));
    }

    /**
     * Retrieves transactions for a specific month and year, optionally paginated.
     *
     * @param year The year.
     * @param month The month (1-12).
     * @param page The page number (default: 0).
     * @param size The number of items per page (default: 20).
     * @param paginated Boolean to indicate if results should be paginated (default: false).
     * @return ResponseEntity with a list of TransactionDTOs or a PaginatedResponse of TransactionDTOs.
     */
    @GetMapping("/monthly/{year}/{month}")
    public ResponseEntity<?> getMonthlyTransactions(
            @PathVariable int year,
            @PathVariable int month,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "false") boolean paginated) {

        if (paginated) {
            Pageable pageRequest = PageRequest.of(page, size);
            Page<Transaction> transactionPage = this.adminService.getTransactionsForMonthPaginated(year, month, pageRequest);
            Page<TransactionDTO> dtoPage = transactionPage.map(this.transactionMapper::fromTransaction);
            return ResponseEntity.ok(new PagedResponse<>(dtoPage.getContent(), dtoPage.getNumber(), dtoPage.getSize(), dtoPage.getTotalElements(), dtoPage.getTotalPages(), dtoPage.isLast(), dtoPage.isFirst()));
        }
        List<Transaction> transactions = this.adminService.getTransactionsForMonth(year, month);
        return ResponseEntity.ok(this.transactionMapper.fromTransactions(transactions));
    }

    /**
     * Retrieves transactions for the current year, optionally paginated.
     *
     * @param page The page number (default: 0).
     * @param size The number of items per page (default: 20).
     * @param paginated Boolean to indicate if results should be paginated (default: false).
     * @return ResponseEntity with a list of TransactionDTOs or a PaginatedResponse of TransactionDTOs.
     */
    @GetMapping("/yearly")
    public ResponseEntity<?> getYearlyTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "false") boolean paginated) {

        if (paginated) {
            Pageable pageRequest = PageRequest.of(page, size);
            Page<Transaction> transactionPage = this.adminService.getTransactionsForCurrentYearPaginated(pageRequest);
            Page<TransactionDTO> dtoPage = transactionPage.map(this.transactionMapper::fromTransaction);
            return ResponseEntity.ok(new PagedResponse<>(dtoPage.getContent(), dtoPage.getNumber(), dtoPage.getSize(), dtoPage.getTotalElements(), dtoPage.getTotalPages(), dtoPage.isLast(), dtoPage.isFirst()));
        }
        List<Transaction> transactions = this.adminService.getTransactionsForCurrentYear();
        return ResponseEntity.ok(this.transactionMapper.fromTransactions(transactions));
    }

    /**
     * Retrieves transactions for a specific year, optionally paginated.
     *
     * @param year The year.
     * @param page The page number (default: 0).
     * @param size The number of items per page (default: 20).
     * @param paginated Boolean to indicate if results should be paginated (default: false).
     * @return ResponseEntity with a list of TransactionDTOs or a PaginatedResponse of TransactionDTOs.
     */
    @GetMapping("/yearly/{year}")
    public ResponseEntity<?> getYearlyTransactions(
            @PathVariable int year,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "false") boolean paginated) {

        if (paginated) {
            Pageable pageRequest = PageRequest.of(page, size);
            Page<Transaction> transactionPage = this.adminService.getTransactionsForYearPaginated(year, pageRequest);
            Page<TransactionDTO> dtoPage = transactionPage.map(this.transactionMapper::fromTransaction);
            return ResponseEntity.ok(new PagedResponse<>(dtoPage.getContent(), dtoPage.getNumber(), dtoPage.getSize(), dtoPage.getTotalElements(), dtoPage.getTotalPages(), dtoPage.isLast(), dtoPage.isFirst()));
        }
        List<Transaction> transactions = this.adminService.getTransactionsForYear(year);
        return ResponseEntity.ok(this.transactionMapper.fromTransactions(transactions));
    }

    /**
     * Retrieves transactions within a specified date and time range, optionally paginated.
     *
     * @param startDate The start date and time of the range.
     * @param endDate The end date and time of the range.
     * @param page The page number (default: 0).
     * @param size The number of items per page (default: 20).
     * @param paginated Boolean to indicate if results should be paginated (default: false).
     * @return ResponseEntity with a list of TransactionDTOs or a PaginatedResponse of TransactionDTOs.
     */
    @GetMapping("/range")
    public ResponseEntity<?> getTransactionsForDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "false") boolean paginated) {

        if (paginated) {
            Pageable pageRequest = PageRequest.of(page, size);
            Page<Transaction> transactionPage = this.adminService.getTransactionsForDateRangePaginated(startDate, endDate, pageRequest);
            Page<TransactionDTO> dtoPage = transactionPage.map(this.transactionMapper::fromTransaction);
            return ResponseEntity.ok(new PagedResponse<>(dtoPage.getContent(), dtoPage.getNumber(), dtoPage.getSize(), dtoPage.getTotalElements(), dtoPage.getTotalPages(), dtoPage.isLast(), dtoPage.isFirst()));
        }
        List<Transaction> transactions = this.adminService.getTransactionsForDateRange(startDate, endDate);
        return ResponseEntity.ok(this.transactionMapper.fromTransactions(transactions));
    }

 //Transaction CSV Downloads

    /**
     * Downloads daily transactions as a CSV file for the current day.
     *
     * @return ResponseEntity containing the CSV data.
     */
    @GetMapping("/download/daily")
    public ResponseEntity<byte[]> downloadDailyTransactions() {
        LocalDate today = LocalDate.now();
        List<Transaction> transactions = this.adminService.getTransactionsForToday();
        List<TransactionDTO> transactionDTOs = this.transactionMapper.fromTransactions(transactions);
        return generateCSVResponse(transactionDTOs, generateFilename("daily", today, null, null, null));
    }

    /**
     * Downloads daily transactions as a CSV file for a specified date.
     *
     * @param date The date for which to download transactions.
     * @return ResponseEntity containing the CSV data.
     */
    @GetMapping("/download/daily/{date}")
    public ResponseEntity<byte[]> downloadDailyTransactions(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<Transaction> transactions = this.adminService.getTransactionsForDay(date);
        List<TransactionDTO> transactionDTOs = this.transactionMapper.fromTransactions(transactions);
        return generateCSVResponse(transactionDTOs, generateFilename("daily", date, null, null, null));
    }

    /**
     * Downloads weekly transactions as a CSV file for the current week.
     *
     * @return ResponseEntity containing the CSV data.
     */
    @GetMapping("/download/weekly")
    public ResponseEntity<byte[]> downloadWeeklyTransactions() {
        LocalDate today = LocalDate.now();
        List<Transaction> transactions = this.adminService.getTransactionsForCurrentWeek();
        List<TransactionDTO> transactionDTOs = this.transactionMapper.fromTransactions(transactions);
        return generateCSVResponse(transactionDTOs, generateFilename("weekly", today, null, null, null));
    }

    /**
     * Downloads weekly transactions as a CSV file for a specified week (based on a date within that week).
     *
     * @param date A date within the week for which to download transactions.
     * @return ResponseEntity containing the CSV data.
     */
    @GetMapping("/download/weekly/{date}")
    public ResponseEntity<byte[]> downloadWeeklyTransactions(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<Transaction> transactions = this.adminService.getTransactionsForWeek(date);
        List<TransactionDTO> transactionDTOs = this.transactionMapper.fromTransactions(transactions);
        return generateCSVResponse(transactionDTOs, generateFilename("weekly", date, null, null, null));
    }

    /**
     * Downloads monthly transactions as a CSV file for the current month.
     *
     * @return ResponseEntity containing the CSV data.
     */
    @GetMapping("/download/monthly")
    public ResponseEntity<byte[]> downloadMonthlyTransactions() {
        LocalDate today = LocalDate.now();
        List<Transaction> transactions = this.adminService.getTransactionsForCurrentMonth();
        List<TransactionDTO> transactionDTOs = this.transactionMapper.fromTransactions(transactions);
        return generateCSVResponse(transactionDTOs, generateFilename("monthly", today, null, null, null));
    }

    /**
     * Downloads monthly transactions as a CSV file for a specified year and month.
     *
     * @param year The year.
     * @param month The month.
     * @return ResponseEntity containing the CSV data.
     */
    @GetMapping("/download/monthly/{year}/{month}")
    public ResponseEntity<byte[]> downloadMonthlyTransactions(@PathVariable int year, @PathVariable int month) {
        List<Transaction> transactions = this.adminService.getTransactionsForMonth(year, month);
        List<TransactionDTO> transactionDTOs = this.transactionMapper.fromTransactions(transactions);
        return generateCSVResponse(transactionDTOs, generateFilename("monthly", null, year, month, null));
    }

    /**
     * Downloads yearly transactions as a CSV file for the current year.
     *
     * @return ResponseEntity containing the CSV data.
     */
    @GetMapping("/download/yearly")
    public ResponseEntity<byte[]> downloadYearlyTransactions() {
        LocalDate today = LocalDate.now();
        List<Transaction> transactions = this.adminService.getTransactionsForCurrentYear();
        List<TransactionDTO> transactionDTOs = this.transactionMapper.fromTransactions(transactions);
        return generateCSVResponse(transactionDTOs, generateFilename("yearly", today, null, null, null));
    }

    /**
     * Downloads yearly transactions as a CSV file for a specified year.
     *
     * @param year The year.
     * @return ResponseEntity containing the CSV data.
     */
    @GetMapping("/download/yearly/{year}")
    public ResponseEntity<byte[]> downloadYearlyTransactions(@PathVariable int year) {
        List<Transaction> transactions = this.adminService.getTransactionsForYear(year);
        List<TransactionDTO> transactionDTOs = this.transactionMapper.fromTransactions(transactions);
        return generateCSVResponse(transactionDTOs, generateFilename("yearly", null, year, null, null));
    }

    /**
     * Downloads transactions for a specified date range as a CSV file.
     *
     * @param startDate The start date and time of the range.
     * @param endDate The end date and time of the range.
     * @return ResponseEntity containing the CSV data.
     */
    @GetMapping("/download/range")
    public ResponseEntity<byte[]> downloadTransactionsForDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<Transaction> transactions = this.adminService.getTransactionsForDateRange(startDate, endDate);
        List<TransactionDTO> transactionDTOs = this.transactionMapper.fromTransactions(transactions);
        return generateCSVResponse(transactionDTOs, generateFilename("custom", startDate.toLocalDate(), null, null, endDate));
    }

    /**
     * Helper method to generate a ResponseEntity for CSV file download.
     *
     * @param transactions The list of TransactionDTOs to include in the CSV.
     * @param filename The desired filename for the CSV.
     * @return ResponseEntity containing the CSV data and appropriate headers.
     */
    private ResponseEntity<byte[]> generateCSVResponse(List<TransactionDTO> transactions, String filename) {
        byte[] csvData = this.csvGenerator.generateTransactionCSV(transactions);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.setContentDispositionFormData("attachment", filename + ".csv");
        headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

        return ResponseEntity.ok()
                .headers(headers)
                .body(csvData);
    }

    /**
     * Helper method to generate a descriptive filename for CSV downloads based on the period type.
     *
     * @param periodType The type of period (e.g., "daily", "weekly", "monthly", "yearly", "custom").
     * @param date A LocalDate relevant to the period (e.g., today's date for daily, or a date within the week/month).
     * @param year An optional year for yearly/monthly reports.
     * @param month An optional month for monthly reports.
     * @param endDate An optional end date for custom ranges.
     * @return The generated filename string.
     */
    private String generateFilename(String periodType, LocalDate date, Integer year, Integer month, LocalDateTime endDate) {
        StringBuilder filename = new StringBuilder("transactions_");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");

        switch (periodType) {
            case "daily":
                filename.append("daily_").append(date.format(formatter));
                break;
            case "weekly":
                // Get the start of the week (Monday)
                LocalDate weekStart = date.minusDays(date.getDayOfWeek().getValue() - 1);
                LocalDate weekEnd = weekStart.plusDays(6);
                filename.append("weekly_").append(weekStart.format(formatter)).append("_to_").append(weekEnd.format(formatter));
                break;
            case "monthly":
                if (year != null && month != null) {
                    filename.append("monthly_").append(year).append("_").append(String.format("%02d", month));
                } else {
                    filename.append("monthly_").append(date.getYear()).append("_").append(String.format("%02d", date.getMonthValue()));
                }
                break;
            case "yearly":
                if (year != null) {
                    filename.append("yearly_").append(year);
                } else {
                    filename.append("yearly_").append(date.getYear());
                }
                break;
            case "custom":
                filename.append("custom_").append(date.format(formatter));
                if (endDate != null) {
                    filename.append("_to_").append(endDate.toLocalDate().format(formatter));
                }
                break;
            default:
                filename.append(periodType).append("_").append(LocalDate.now().format(formatter));
                break;
        }
        return filename.toString();
    }
}