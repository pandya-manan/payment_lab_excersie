package com.payment.entity;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "payments")
public class PaymentRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private Double amount;
    private String method; // "UPI"
    private String upiId;
    private String status; // PENDING, SUCCESS, FAILED
    private Instant createdAt = Instant.now();
    // getters/setters
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Long getUserId(){return userId;} public void setUserId(Long u){this.userId=u;}
    public Double getAmount(){return amount;} public void setAmount(Double a){this.amount=a;}
    public String getMethod(){return method;} public void setMethod(String m){this.method=m;}
    public String getUpiId(){return upiId;} public void setUpiId(String u){this.upiId=u;}
    public String getStatus(){return status;} public void setStatus(String s){this.status=s;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant t){this.createdAt=t;}
}
