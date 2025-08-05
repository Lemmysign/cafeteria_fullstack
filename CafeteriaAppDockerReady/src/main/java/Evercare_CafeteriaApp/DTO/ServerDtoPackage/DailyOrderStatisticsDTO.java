package Evercare_CafeteriaApp.DTO.ServerDtoPackage;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects; // Import for Objects.hash and Objects.equals

public class DailyOrderStatisticsDTO {
    private LocalDate date;
    private Long totalOrders;
    private BigDecimal totalSales;

    public DailyOrderStatisticsDTO() {
        // Default constructor
    }

    public DailyOrderStatisticsDTO(LocalDate date, Long totalOrders, BigDecimal totalSales) {
        this.date = date;
        this.totalOrders = totalOrders;
        this.totalSales = totalSales;
    }

    // --- Getters and Setters ---

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Long getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(Long totalOrders) {
        this.totalOrders = totalOrders;
    }

    public BigDecimal getTotalSales() {
        return totalSales;
    }

    public void setTotalSales(BigDecimal totalSales) {
        this.totalSales = totalSales;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DailyOrderStatisticsDTO that = (DailyOrderStatisticsDTO) o;
        return Objects.equals(date, that.date) &&
                Objects.equals(totalOrders, that.totalOrders) &&
                Objects.equals(totalSales, that.totalSales);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date, totalOrders, totalSales);
    }

    @Override
    public String toString() {
        return "DailyOrderStatisticsDTO{" +
                "date=" + date +
                ", totalOrders=" + totalOrders +
                ", totalSales=" + totalSales +
                '}';
    }
}