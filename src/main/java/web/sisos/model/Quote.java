package web.sisos.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.hibernate.annotations.DynamicUpdate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import web.sisos.common.enums.QuoteStatus;

@Entity
@Table(name = "quote")
@DynamicUpdate
public class Quote {

    @Id
    @SequenceGenerator(name = "quote_id_seq_gen", sequenceName = "quote_id_seq", allocationSize = 1)
    @GeneratedValue(generator = "quote_id_seq_gen", strategy = GenerationType.SEQUENCE)
    @Column(name = "id")
    private Long id;
    @Column(name = "amount", precision = 12, scale = 2)
    private BigDecimal amount;
    @Column(name = "deadline_days")
    private Integer deadlineDays;
    @Column(name = "send_date")
    private LocalDate sendDate;
    @Column(name = "expiration_date")
    private LocalDate expirationDate;
    @Column(name = "notes")
    private String notes;
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private QuoteStatus status = QuoteStatus.PENDING;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_request_id")
    private ServiceRequest serviceRequest;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_provider_id")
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
