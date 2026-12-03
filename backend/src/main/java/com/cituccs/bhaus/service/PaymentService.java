package com.cituccs.bhaus.service;

import com.cituccs.bhaus.dto.Dtos.*;
import com.cituccs.bhaus.entity.*;
import com.cituccs.bhaus.exception.ApiException;
import com.cituccs.bhaus.repository.*;
import com.cituccs.bhaus.security.Access;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

@Service
public class PaymentService {
    private static final int MAX_RECEIPT_BYTES = 5 * 1024 * 1024;
    private static final long MAX_RECEIPT_PIXELS = 20_000_000L;

    private final PaymentRepository repo;
    private final UserRepository users;
    private final PaymentReceiptRepository receipts;

    public PaymentService(PaymentRepository repo, UserRepository users, PaymentReceiptRepository receipts) {
        this.repo = repo;
        this.users = users;
        this.receipts = receipts;
    }

    public List<PaymentDto> list(Long userId, String role) {
        List<Payment> rows = Access.isAdmin(role)
                ? repo.findAllByOrderByDueDateDesc()
                : repo.findByTenantIdOrderByDueDateDesc(userId);
        return rows.stream().map(PaymentDto::from).toList();
    }

    public void create(BillForm f) {
        if (f.tenantId() == null || Access.blank(f.description()) || f.amount() == null || f.dueDate() == null)
            throw ApiException.bad("Tenant, description, amount and due date are required");
        if (f.amount().compareTo(BigDecimal.ZERO) <= 0) throw ApiException.bad("Amount must be more than 0");
        User t = users.findById(f.tenantId()).filter(u -> u.role == Role.TENANT)
                .orElseThrow(() -> ApiException.bad("Tenant not found"));
        Payment p = new Payment();
        p.tenant = t;
        p.description = f.description().trim();
        p.amount = f.amount();
        p.dueDate = f.dueDate();
        repo.save(p);
    }

    @Transactional
    public void submitPayment(Long id, Long userId, String role, String method, byte[] receiptImage) {
        Access.requireTenant(role);
        Payment p = repo.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Not found"));
        if (!p.tenant.id.equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Not allowed");
        }
        if ("Paid".equals(p.status)) throw ApiException.bad("Already paid");
        if (!"Unpaid".equals(p.status)) throw ApiException.bad("Payment is already awaiting admin verification");

        validateMethod(method);
        String contentType = validateReceiptImage(receiptImage);
        PaymentReceipt receipt = new PaymentReceipt();
        receipt.payment = p;
        receipt.image = receiptImage;
        receipts.save(receipt);

        p.status = "Pending Verification";
        p.method = method;
        p.receiptContentType = contentType;
        p.paidAt = null;
        repo.save(p);
    }

    public void pay(Long id, String role, String method) {
        Access.requireAdmin(role);
        Payment p = repo.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Not found"));
        if ("Paid".equals(p.status)) throw ApiException.bad("Already paid");

        validateMethod(method);
        p.status = "Paid";
        p.method = method;
        p.paidAt = LocalDateTime.now();
        repo.save(p);
    }

    @Transactional
    public void rejectSubmission(Long id, String role) {
        Access.requireAdmin(role);
        Payment p = repo.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Not found"));
        if (!"Pending Verification".equals(p.status)) {
            throw ApiException.bad("Only payment submissions awaiting verification can be rejected");
        }
        receipts.deleteById(id);
        p.status = "Unpaid";
        p.method = null;
        p.receiptContentType = null;
        p.paidAt = null;
        repo.save(p);
    }

    @Transactional(readOnly = true)
    public ReceiptFile getReceipt(Long id, Long userId, String role) {
        boolean admin = Access.isAdmin(role);
        if (!admin) Access.requireTenant(role);

        Payment p = repo.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Not found"));
        if (!admin && !p.tenant.id.equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Not allowed");
        }
        if (p.receiptContentType == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Receipt not found");
        }
        PaymentReceipt receipt = receipts.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Receipt not found"));
        return new ReceiptFile(receipt.image, p.receiptContentType);
    }

    private String validateReceiptImage(byte[] image) {
        if (image == null || image.length == 0) throw ApiException.bad("A receipt image is required");
        if (image.length > MAX_RECEIPT_BYTES) throw ApiException.bad("Receipt image must be 5 MB or smaller");

        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(image))) {
            if (input == null) throw ApiException.bad("Receipt must be a valid PNG or JPEG image");
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw ApiException.bad("Receipt must be a valid PNG or JPEG image");

            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                if (!"png".equals(format) && !"jpeg".equals(format)) {
                    throw ApiException.bad("Receipt must be a PNG or JPEG image");
                }
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0 || (long) width * height > MAX_RECEIPT_PIXELS) {
                    throw ApiException.bad("Receipt image dimensions are too large");
                }
                return "png".equals(format) ? "image/png" : "image/jpeg";
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw ApiException.bad("Receipt must be a valid PNG or JPEG image");
        }
    }

    private void validateMethod(String method) {
        if (!"Cash".equals(method) && !"GCash".equals(method)) {
            throw ApiException.bad("Choose Cash or GCash");
        }
    }

    public record ReceiptFile(byte[] image, String contentType) {}
}
