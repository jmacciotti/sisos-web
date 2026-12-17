package web.sisos.quote;

import java.math.BigDecimal;
import java.time.LocalDate;

import web.sisos.common.enums.QuoteStatus;
import web.sisos.provider.ServiceProvider;
import web.sisos.request.ServiceRequest;

public class Quote {
    private Long id;
    private BigDecimal amount;
    private Integer deadlineDays;
    private LocalDate sendDate;
    private LocalDate expirationDate;
    private String notes;
    private QuoteStatus status = QuoteStatus.PENDING;
    private ServiceRequest serviceRequest;
    private ServiceProvider serviceProvider;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Integer getDeadlineDays() {
        return deadlineDays;
    }

    public void setDeadlineDays(Integer deadlineDays) {
        this.deadlineDays = deadlineDays;
    }

    public LocalDate getSendDate() {
        return sendDate;
    }

    public void setSendDate(LocalDate sendDate) {
        this.sendDate = sendDate;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDate expirationDate) {
        this.expirationDate = expirationDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public QuoteStatus getStatus() {
        return status;
    }

    public void setStatus(QuoteStatus status) {
        this.status = status;
    }

    public ServiceRequest getServiceRequest() {
        return serviceRequest;
    }

    public void setServiceRequest(ServiceRequest serviceRequest) {
        this.serviceRequest = serviceRequest;
    }

    public ServiceProvider getServiceProvider() {
        return serviceProvider;
    }

    public void setServiceProvider(ServiceProvider serviceProvider) {
        this.serviceProvider = serviceProvider;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((id == null) ? 0 : id.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        } 
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        } 
        Quote other = (Quote) obj;
        return id != null ? id.equals(other.id) : other.id == null;
    }

    @Override
    public String toString() {
        return "Quote{" +
                "id=" + id +
                ", amount=" + amount +
                ", deadlineDays=" + deadlineDays +
                ", sendDate=" + sendDate +
                ", expirationDate=" + expirationDate +
                ", notes='" + notes + '\'' +
                ", status=" + status +
                '}';
    }
}
