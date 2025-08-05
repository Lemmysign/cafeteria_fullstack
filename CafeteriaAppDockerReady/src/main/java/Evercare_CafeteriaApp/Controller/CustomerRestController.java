package Evercare_CafeteriaApp.Controller;

import Evercare_CafeteriaApp.DTO.CustomerDtoPackage.CustomerRegisterDTO;
import Evercare_CafeteriaApp.Model.Customer;
import Evercare_CafeteriaApp.Model.EmailVerificationToken;
import Evercare_CafeteriaApp.Repository.CustomerRepoPackage.CustomerRepository;
import Evercare_CafeteriaApp.Repository.CustomerRepoPackage.EmailVerificationTokenRepository;
import Evercare_CafeteriaApp.Services.CustomerService;
import Evercare_CafeteriaApp.Services.PasswordResetService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/customers")
public class CustomerRestController {

    private final CustomerService customerService;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final CustomerRepository customerRepository; // Declared here
    private final PasswordResetService passwordResetService; // Declared here

    // Constructor with all dependencies injected
    public CustomerRestController(CustomerService customerService,
                                  EmailVerificationTokenRepository emailVerificationTokenRepository,
                                  CustomerRepository customerRepository,
                                  PasswordResetService passwordResetService) {
        this.customerService = customerService;
        this.emailVerificationTokenRepository = emailVerificationTokenRepository;
        this.customerRepository = customerRepository; // Initialized here
        this.passwordResetService = passwordResetService; // Initialized here
    }

    /**
     * Registers a new customer.
     * Invalidates any existing session and creates a new one with the customer's email.
     *
     * @param customerRegisterDTO DTO containing customer registration details.
     * @param request HttpServletRequest to manage session.
     * @return ResponseEntity with a success message.
     */
    @PostMapping("/register")
    public ResponseEntity<String> registerCustomer(@RequestBody CustomerRegisterDTO customerRegisterDTO, HttpServletRequest request) {
        Customer registeredCustomer = this.customerService.register(customerRegisterDTO);

        // Invalidate any existing session for security
        HttpSession existingSession = request.getSession(false);
        if (existingSession != null) {
            existingSession.invalidate();
        }

        // Create a new session and store customer email
        HttpSession session = request.getSession(true);
        session.setAttribute("customerEmail", registeredCustomer.getEmail());

        return ResponseEntity.ok("Customer registered successfully: " + registeredCustomer.getEmail());
    }

    /**
     * Verifies a customer's email using a token.
     *
     * @param token The email verification token.
     * @return ResponseEntity indicating success or failure of verification.
     */
    @GetMapping("/verify")
    public ResponseEntity<Map<String, String>> verifyEmail(@RequestParam String token) {
        Optional<EmailVerificationToken> optionalToken = this.emailVerificationTokenRepository.findByToken(token);

        if (optionalToken.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid or expired token."));
        }

        EmailVerificationToken emailVerificationToken = optionalToken.get();
        Customer customer = emailVerificationToken.getCustomer();

        // Mark customer as verified and remove the token
        customer.setVerified(true);
        customer.setEmailVerificationToken(null); // Disassociate token from customer
        this.customerRepository.save(customer);

        this.emailVerificationTokenRepository.delete(emailVerificationToken);
        this.emailVerificationTokenRepository.flush(); // Ensure deletion is committed immediately

        // Double-check if token was actually deleted (optional, but good for debugging)
        boolean tokenExists = this.emailVerificationTokenRepository.existsByToken(token);
        if (tokenExists) {
            return ResponseEntity.internalServerError().body(Map.of("message", "Error: Token deletion failed!"));
        }
        return ResponseEntity.ok().body(Map.of("message", "Email verified successfully!"));
    }

    /**
     * Handles customer login.
     * Invalidates any old session and creates a new one, storing customer ID and email.
     *
     * @param email The customer's email.
     * @param password The customer's password.
     * @param request HttpServletRequest to manage session.
     * @return ResponseEntity with customer details on success, or an error message on failure.
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestParam String email, @RequestParam String password, HttpServletRequest request) {
        try {
            // Invalidate any old session for security
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }

            Customer customer = this.customerService.login(email, password);

            // Update last action time
            customer.setLastActionTime(LocalDateTime.now());
            this.customerRepository.save(customer);

            // Create a new session and store customer details
            HttpSession newSession = request.getSession(true);
            newSession.setAttribute("customerId", customer.getId());
            newSession.setAttribute("customerEmail", customer.getEmail());

            // Prepare response map
            Map<String, Object> response = new HashMap<>();
            response.put("name", customer.getName());
            response.put("id", customer.getId());
            response.put("balance", (customer.getBalance() != null) ? customer.getBalance() : BigDecimal.ZERO);
            response.put("locked", customer.isLocked()); // Boolean.valueOf is redundant for primitive boolean

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // Return bad request with error message
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Handles customer logout.
     * Invalidates the current session and clears the JSESSIONID cookie.
     *
     * @param request HttpServletRequest to access session.
     * @param response HttpServletResponse to modify headers (for cookie).
     * @return ResponseEntity with a success message.
     */
    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate(); // Invalidate the session
        }

        // Clear the JSESSIONID cookie to ensure complete logout
        response.setHeader("Set-Cookie", "JSESSIONID=; Path=/; HttpOnly; Max-Age=0");
        return ResponseEntity.ok("Logged out successfully.");
    }

    /**
     * Retrieves the current logged-in customer's details.
     *
     * @param request HttpServletRequest to access session.
     * @return ResponseEntity with customer details or an unauthorized/bad request status.
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentCustomer(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("customerEmail") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in"); // Use HttpStatus enum directly
        }

        String email = (String) session.getAttribute("customerEmail");

        try {
            Customer customer = this.customerService.findByEmail(email);
            Map<String, Object> response = new HashMap<>();
            response.put("id", customer.getId());
            response.put("name", customer.getName());
            response.put("email", customer.getEmail());
            response.put("balance", (customer.getBalance() != null) ? customer.getBalance() : BigDecimal.ZERO);
            response.put("locked", customer.isLocked()); // Boolean.valueOf is redundant

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Toggles the lock status of a customer account.
     *
     * @param id The ID of the customer to toggle lock status.
     * @return ResponseEntity with the new lock status and a message.
     */
    @PutMapping("/{id}/toggle-lock")
    public ResponseEntity<Map<String, Object>> toggleCustomerLock(@PathVariable Long id) {
        boolean isLocked = this.customerService.toggleAccountLock(id); // Method likely returns primitive boolean

        Map<String, Object> response = new HashMap<>();
        response.put("isLocked", isLocked); // Boolean.valueOf is redundant
        response.put("message", isLocked ? "account locked" : "account unlocked");

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves the account lock status for a given customer ID.
     *
     * @param id The ID of the customer.
     * @return ResponseEntity with the lock status.
     */
    @GetMapping("/{id}/lock-status")
    public ResponseEntity<Map<String, Boolean>> getAccountLockStatus(@PathVariable Long id) {
        Boolean isLocked = this.customerService.isAccountLocked(id);
        Map<String, Boolean> response = new HashMap<>();
        response.put("isLocked", isLocked);
        return ResponseEntity.ok(response);
    }

    /**
     * Handles credit transfer between customers.
     * Validates the sender's session before processing the transfer.
     *
     * @param receiverId The ID of the receiving customer.
     * @param amount The amount to transfer.
     * @param request HttpServletRequest to get sender's details from session.
     * @return ResponseEntity with a success message or error.
     */
    @PostMapping("/transfer")
    public ResponseEntity<?> transferCredit(@RequestParam Long receiverId,
                                            @RequestParam BigDecimal amount,
                                            HttpServletRequest request) {
        // Validate session first
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("customerEmail") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Not logged in. Please log in to transfer credits."));
        }

        // Process the transfer
        String response = this.customerService.transferCredit(receiverId, amount, request);
        return ResponseEntity.ok(response);
    }



    /**
     * Validates a receiver ID and returns the receiver's name.
     *
     * @param receiverId The ID of the receiver to validate.
     * @return ResponseEntity with the receiver's name.
     */
    @GetMapping("/validate-receiver/{receiverId}")
    public ResponseEntity<String> validateReceiver(@PathVariable Long receiverId) {
        String receiverName = this.customerService.getReceiverName(receiverId);
        return ResponseEntity.ok(receiverName);
    }

    /**
     * Handles the "forgot password" request by sending a reset email.
     *
     * @param request A map containing the "email" of the user.
     * @return ResponseEntity with a success message or an error.
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");

        try {
            this.passwordResetService.sendResetPasswordEmail(email);
            return ResponseEntity.ok().body(Map.of("message", "Password reset email sent successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Validates a password reset token.
     *
     * @param token The password reset token.
     * @return ResponseEntity with a redirect URL and validation status, or an error.
     */
    @GetMapping("/reset-password")
    public ResponseEntity<?> validateResetToken(@RequestParam String token) {
        try {
            this.passwordResetService.validateToken(token);
            // Construct the redirect URL for the frontend
            return ResponseEntity.ok().body(Map.of("redirectUrl", "http://10.20.20.55:3000/reset-password?token=" + token, "valid", true)); // Boolean.valueOf is redundant
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage(), "valid", false)); // Boolean.valueOf is redundant
        }
    }

    /**
     * Resets the user's password using a valid token and new password.
     *
     * @param request A map containing the "token" and "newPassword".
     * @return ResponseEntity with a success message or an error.
     */
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        String token = request.get("token");
        String newPassword = request.get("newPassword");

        try {
            String result = this.passwordResetService.resetPassword(token, newPassword);
            return ResponseEntity.ok().body(Map.of("message", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}