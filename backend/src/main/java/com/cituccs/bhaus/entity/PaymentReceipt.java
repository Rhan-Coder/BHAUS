package com.cituccs.bhaus.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "payment_receipts")
public class PaymentReceipt {
    @Id
    @Column(name = "payment_id")
    public Long paymentId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "payment_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    public Payment payment;

    @Column(nullable = false, length = 5_242_880)
    public byte[] image;
}
