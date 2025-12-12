package com.GOBRIN.LAB9;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public InvoiceService(InvoiceRepository invoiceRepository,
                          CustomerRepository customerRepository,
                          ProductRepository productRepository) {
        this.invoiceRepository = invoiceRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    public Optional<Invoice> getInvoiceById(Long id) {
        return invoiceRepository.findById(id);
    }

    public Invoice createInvoice(InvoiceRequest request) {
        // Find customer
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // Create invoice
        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(generateInvoiceNumber());
        invoice.setIssueDate(LocalDateTime.now());
        invoice.setDueDate(request.getDueDate());
        invoice.setCustomer(customer);
        invoice.setStatus("PENDING");

        // Add products and calculate total
        double total = 0.0;
        Set<Product> products = productRepository.findAllByIdIn(request.getProductIds());

        for (Product product : products) {
            invoice.addProduct(product);
            total += product.getPrice() * request.getQuantities().getOrDefault(product.getId(), 1);
        }

        invoice.setTotalAmount(total);

        return invoiceRepository.save(invoice);
    }

    public Optional<Invoice> updateInvoice(Long id, Invoice invoiceDetails) {
        return invoiceRepository.findById(id)
                .map(existingInvoice -> {
                    existingInvoice.setStatus(invoiceDetails.getStatus());
                    existingInvoice.setDueDate(invoiceDetails.getDueDate());
                    existingInvoice.setTotalAmount(invoiceDetails.getTotalAmount());
                    return invoiceRepository.save(existingInvoice);
                });
    }

    public boolean deleteInvoice(Long id) {
        if (invoiceRepository.existsById(id)) {
            invoiceRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public List<Invoice> getInvoicesByCustomer(Long customerId) {
        return invoiceRepository.findByCustomerId(customerId);
    }

    private String generateInvoiceNumber() {
        return "INV-" + System.currentTimeMillis();
    }

    // DTO for invoice creation
    public static class InvoiceRequest {
        private Long customerId;
        private List<Long> productIds;
        private LocalDateTime dueDate;
        private java.util.Map<Long, Integer> quantities;

        // Getters and setters
        public Long getCustomerId() { return customerId; }
        public void setCustomerId(Long customerId) { this.customerId = customerId; }

        public List<Long> getProductIds() { return productIds; }
        public void setProductIds(List<Long> productIds) { this.productIds = productIds; }

        public LocalDateTime getDueDate() { return dueDate; }
        public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }

        public java.util.Map<Long, Integer> getQuantities() { return quantities; }
        public void setQuantities(java.util.Map<Long, Integer> quantities) { this.quantities = quantities; }
    }
}