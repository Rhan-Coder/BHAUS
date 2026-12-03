package com.cituccs.bhaus.controller;

import com.cituccs.bhaus.dto.Dtos.*;
import com.cituccs.bhaus.exception.ApiException;
import com.cituccs.bhaus.security.Access;
import com.cituccs.bhaus.service.PaymentService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService service;

    public PaymentController(PaymentService service) { this.service = service; }

    @GetMapping
    public List<PaymentDto> list(@RequestAttribute("userId") Long userId, @RequestAttribute("role") String role) {
        return service.list(userId, role);
    }

    // admin creates a bill for a tenant
    @PostMapping
    public Map<String, Boolean> create(@RequestAttribute("role") String role, @RequestBody BillForm form) {
        Access.requireAdmin(role);
        service.create(form);
        return Map.of("ok", true);
    }

    @PatchMapping("/{id}/pay")
    public Map<String, Boolean> pay(@PathVariable Long id, @RequestAttribute("role") String role,
                                    @RequestBody PayRequest body) {
        service.pay(id, role, body.method());
        return Map.of("ok", true);
    }

    @PostMapping(value = "/{id}/submit", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Boolean> submit(@PathVariable Long id, @RequestAttribute("userId") Long userId,
                                       @RequestAttribute("role") String role,
                                       @RequestParam("method") String method,
                                       @RequestParam("receipt") MultipartFile receipt) {
        if (receipt.isEmpty()) throw ApiException.bad("A receipt image is required");
        if (receipt.getSize() > 5 * 1024 * 1024)
            throw ApiException.bad("Receipt image must be 5 MB or smaller");
        try {
            service.submitPayment(id, userId, role, method, receipt.getBytes());
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to read uploaded receipt image");
        }
        return Map.of("ok", true);
    }

    @GetMapping("/{id}/receipt")
    public ResponseEntity<byte[]> receipt(@PathVariable Long id,
                                          @RequestAttribute("userId") Long userId,
                                          @RequestAttribute("role") String role) {
        PaymentService.ReceiptFile receipt = service.getReceipt(id, userId, role);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(receipt.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"payment-receipt\"")
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .header("X-Content-Type-Options", "nosniff")
                .body(receipt.image());
    }

    @PatchMapping("/{id}/reject")
    public Map<String, Boolean> rejectSubmission(@PathVariable Long id, @RequestAttribute("role") String role) {
        service.rejectSubmission(id, role);
        return Map.of("ok", true);
    }
}
