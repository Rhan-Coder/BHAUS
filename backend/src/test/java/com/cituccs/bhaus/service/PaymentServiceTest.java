package com.cituccs.bhaus.service;

import com.cituccs.bhaus.entity.Payment;
import com.cituccs.bhaus.entity.PaymentReceipt;
import com.cituccs.bhaus.entity.User;
import com.cituccs.bhaus.exception.ApiException;
import com.cituccs.bhaus.repository.PaymentReceiptRepository;
import com.cituccs.bhaus.repository.PaymentRepository;
import com.cituccs.bhaus.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {
    @Mock private PaymentRepository payments;
    @Mock private UserRepository users;
    @Mock private PaymentReceiptRepository receipts;
    private PaymentService service;

    @BeforeEach
    void setUp() {
        service = new PaymentService(payments, users, receipts);
    }

    @Test
    void tenantPaymentWithReceiptIsSubmittedForAdminVerification() throws IOException {
        Payment payment = payment("Unpaid");
        byte[] image = pngImage();
        when(payments.findById(12L)).thenReturn(Optional.of(payment));

        service.submitPayment(12L, 7L, "TENANT", "GCash", image);

        assertEquals("Pending Verification", payment.status);
        assertEquals("GCash", payment.method);
        assertEquals("image/png", payment.receiptContentType);
        assertNull(payment.paidAt);
        verify(payments).save(payment);
        ArgumentCaptor<PaymentReceipt> receipt = ArgumentCaptor.forClass(PaymentReceipt.class);
        verify(receipts).save(receipt.capture());
        assertArrayEquals(image, receipt.getValue().image);
        assertEquals(payment, receipt.getValue().payment);
    }

    @Test
    void tenantSubmissionRejectsInvalidReceiptImages() {
        Payment payment = payment("Unpaid");
        when(payments.findById(12L)).thenReturn(Optional.of(payment));

        assertThrows(ApiException.class, () -> service.submitPayment(12L, 7L, "TENANT", "GCash", null));
        assertThrows(ApiException.class,
                () -> service.submitPayment(12L, 7L, "TENANT", "GCash", new byte[]{1, 2, 3}));

        verify(payments, never()).save(any(Payment.class));
        verify(receipts, never()).save(any(PaymentReceipt.class));
    }

    @Test
    void adminConfirmationMarksPaymentPaid() {
        Payment payment = payment("Pending Verification");
        payment.method = "GCash";
        when(payments.findById(12L)).thenReturn(Optional.of(payment));

        service.pay(12L, "ADMIN", "GCash");

        assertEquals("Paid", payment.status);
        assertEquals("GCash", payment.method);
        assertNotNull(payment.paidAt);
        verify(payments).save(payment);
    }

    @Test
    void adminRejectionReturnsPaymentToUnpaid() {
        Payment payment = payment("Pending Verification");
        payment.method = "GCash";
        payment.receiptContentType = "image/png";
        when(payments.findById(12L)).thenReturn(Optional.of(payment));

        service.rejectSubmission(12L, "ADMIN");

        assertEquals("Unpaid", payment.status);
        assertNull(payment.method);
        assertNull(payment.receiptContentType);
        assertNull(payment.paidAt);
        verify(receipts).deleteById(12L);
        verify(payments).save(payment);
    }

    @Test
    void tenantCanViewOwnReceiptButNotAnotherTenants() throws IOException {
        Payment payment = payment("Pending Verification");
        payment.receiptContentType = "image/png";
        PaymentReceipt receipt = new PaymentReceipt();
        receipt.image = pngImage();
        when(payments.findById(12L)).thenReturn(Optional.of(payment));
        when(receipts.findById(12L)).thenReturn(Optional.of(receipt));

        PaymentService.ReceiptFile file = service.getReceipt(12L, 7L, "TENANT");

        assertArrayEquals(receipt.image, file.image());
        assertEquals("image/png", file.contentType());
        assertThrows(ApiException.class, () -> service.getReceipt(12L, 8L, "TENANT"));
    }

    @Test
    void tenantCannotRejectPaymentSubmission() {
        assertThrows(ApiException.class, () -> service.rejectSubmission(12L, "TENANT"));

        verify(payments, never()).findById(12L);
    }

    @Test
    void tenantCannotMarkPaymentPaidDirectly() {
        assertThrows(ApiException.class, () -> service.pay(12L, "TENANT", "GCash"));

        verify(payments, never()).findById(12L);
    }

    private Payment payment(String status) {
        User tenant = new User();
        tenant.id = 7L;
        Payment payment = new Payment();
        payment.id = 12L;
        payment.tenant = tenant;
        payment.status = status;
        return payment;
    }

    private byte[] pngImage() throws IOException {
        BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, "png", output);
        return output.toByteArray();
    }
}
