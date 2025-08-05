package Evercare_CafeteriaApp.Services;
import Evercare_CafeteriaApp.DTO.CustomerDtoPackage.CustomerRegisterDTO;
import Evercare_CafeteriaApp.DTO.CustomerDtoPackage.DisplayUserNameIdDTO;
import Evercare_CafeteriaApp.Model.Customer;
import Evercare_CafeteriaApp.Services.EmailService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.math.BigDecimal;



public interface CustomerService {

    Customer login(String email, String password);

    Customer register(CustomerRegisterDTO customerRegisterDTO);

    void logout(HttpServletRequest request, HttpServletResponse response);

    Boolean toggleAccountLock(Long id);

    Boolean isAccountLocked(Long id);

    String transferCredit(Long receiverId, BigDecimal amount, HttpServletRequest request);

    void sendTransferEmails(Customer sender, Customer receiver, BigDecimal amount);

    Customer findByEmail(String email);

    DisplayUserNameIdDTO getCustomerBasicInfoByEmail(String email);

    String getReceiverName(Long receiverId);

    void autoLockCustomersAfterFiveMinutes();

    EmailService getEmailService();
}