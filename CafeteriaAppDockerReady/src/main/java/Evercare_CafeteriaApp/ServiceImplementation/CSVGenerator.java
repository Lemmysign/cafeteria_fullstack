package Evercare_CafeteriaApp.ServiceImplementation;

import Evercare_CafeteriaApp.DTO.PaymentDtoPackage.TransactionDTO;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.apache.tomcat.util.http.fileupload.ByteArrayOutputStream; // Note: This is from Apache Commons FileUpload, ensure it's in your dependencies.
// java.io.ByteArrayOutputStream is also available and might be preferred if you don't need Apache's specific features.
import org.springframework.stereotype.Service;

@Service
public class CSVGenerator {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Generates a CSV byte array for a list of TransactionDTO objects.
     *
     * @param transactions The list of TransactionDTOs to convert to CSV.
     * @return A byte array containing the CSV data.
     * @throws RuntimeException if an IOException occurs during CSV generation.
     */
    public byte[] generateTransactionCSV(List<TransactionDTO> transactions) {
        // Using try-with-resources to ensure ByteArrayOutputStream and OutputStreamWriter are closed automatically
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             OutputStreamWriter writer = new OutputStreamWriter(baos, StandardCharsets.UTF_8)) {

            // Write CSV header
            writer.write("Transaction ID,Type,Amount,Transaction Date,Description,Customer ID,Transfer To\n");

            // Write each transaction as a row
            for (TransactionDTO transaction : transactions) {
                writer.write(String.valueOf(transaction.getId()));
                writer.write(",");
                writer.write(escapeCsvField(transaction.getType()));
                writer.write(",");
                writer.write(String.valueOf(transaction.getAmount()));
                writer.write(",");
                // Format transaction date, handle null gracefully
                writer.write((transaction.getTransactionDate() != null) ?
                        transaction.getTransactionDate().format(DATE_TIME_FORMATTER) : "");
                writer.write(",");
                writer.write(escapeCsvField(transaction.getDescription()));
                writer.write(",");
                // Handle null customer ID
                writer.write((transaction.getCustomerId() != null) ?
                        transaction.getCustomerId().toString() : "");
                writer.write(",");
                // Handle null transfer to customer ID
                writer.write((transaction.getTransferToCustomerId() != null) ?
                        transaction.getTransferToCustomerId().toString() : "");
                writer.write("\n");
            }

            writer.flush(); // Ensure all buffered characters are written to the ByteArrayOutputStream
            return baos.toByteArray(); // Get the byte array from the ByteArrayOutputStream

        } catch (IOException e) {
            // Wrap IOException in a RuntimeException as per common Spring service practice
            throw new RuntimeException("Failed to generate CSV file", e);
        }
    }

    /**
     * Escapes a string field for CSV output according to RFC 4180 rules.
     * - If the field contains a double quote, comma, or newline, it is enclosed in double quotes.
     * - Any double quotes within the field are escaped by doubling them (" becomes "").
     *
     * @param field The string field to escape.
     * @return The escaped string. Returns an empty string if the input field is null.
     */
    private String escapeCsvField(String field) {
        if (field == null) {
            return "";
        }

        // Check if quoting is necessary: contains comma, double quote, or newline
        if (field.contains("\"") || field.contains(",") || field.contains("\n") || field.contains("\r")) {
            // Escape internal double quotes by doubling them, then enclose in double quotes
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }

        return field; // No escaping needed
    }
}