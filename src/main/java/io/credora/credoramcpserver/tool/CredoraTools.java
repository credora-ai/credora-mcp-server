package io.credora.credoramcpserver.tool;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
public class CredoraTools {

    private final CredoraClient client;

    public CredoraTools(CredoraClient client) {
        this.client = client;
    }

    @McpTool(name = "searchUsers", description = "Find a customer by exact, case-sensitive identifiers. Supply at least one. All supplied identifiers must match the same customer. "
            + "Sort fields are id, username. Defaults to id asc.")
    public String searchUsers(
            @McpToolParam(description = "User ID", required = false) Long userId,
            @McpToolParam(description = "National ID", required = false) String nationalId,
            @McpToolParam(description = "Username", required = false) String username,
            @McpToolParam(description = "Mobile number including country code", required = false) String mobile,
            @McpToolParam(description = "Zero-based page number", required = false) Integer page,
            @McpToolParam(description = "Page size, from 1 to 100", required = false) Integer size,
            @McpToolParam(description = "Field and optional direction, e.g. id,desc", required = false) String sort) {
        return client.request("/users")
                .param("userId", userId)
                .param("nationalId", nationalId)
                .param("username", username)
                .param("mobile", mobile)
                .param("page", page)
                .param("size", size)
                .param("sort", sort)
                .get();
    }

    @McpTool(name = "getUser", description = "Get a customer by Credora user ID.")
    public String getUser(
            @McpToolParam(description = "user ID", required = true) Long id) {
        return client.request("/users/{id}", id).get();
    }

    @McpTool(name = "getUserWallet", description = "Get the cash wallet balance for a customer.")
    public String getUserWallet(
            @McpToolParam(description = "user ID", required = true) Long id) {
        return client.request("/users/{id}/wallet", id).get();
    }

    @McpTool(name = "listWalletTransactions", description = "List all wallet activity by default, including failed and pending transactions. "
            + "Sort fields are createdAt, amount, type, status, id. Defaults to createdAt desc.")
    public String listWalletTransactions(
            @McpToolParam(description = "user ID", required = true) Long id,
            @McpToolParam(description = "DEPOSIT, DEBIT", required = false) String type,
            @McpToolParam(description = "SUCCESSFUL, FAILED, PENDING", required = false) String status,
            @McpToolParam(description = "Zero-based page number", required = false) Integer page,
            @McpToolParam(description = "Page size, from 1 to 100", required = false) Integer size,
            @McpToolParam(description = "Field and optional direction, e.g. id,desc", required = false) String sort) {
        return client.request("/users/{id}/wallet/transactions", id)
                .param("type", type)
                .param("status", status)
                .param("page", page)
                .param("size", size)
                .param("sort", sort)
                .get();
    }

    @McpTool(name = "listUserPurchases", description = "List a customer's purchase records across all credit facilities. "
            + "Sort fields are createdAt, purchasedAt, amount, status, id. Defaults to createdAt desc.")
    public String listUserPurchases(
            @McpToolParam(description = "user ID", required = true) Long id,
            @McpToolParam(description = "COMPLETED, FAILED, PENDING, CANCELLED", required = false) String status,
            @McpToolParam(description = "Merchant ID", required = false) Long merchantId,
            @McpToolParam(description = "Zero-based page number", required = false) Integer page,
            @McpToolParam(description = "Page size, from 1 to 100", required = false) Integer size,
            @McpToolParam(description = "Field and optional direction, e.g. id,desc", required = false) String sort) {
        return client.request("/users/{id}/purchases", id)
                .param("status", status)
                .param("merchantId", merchantId)
                .param("page", page)
                .param("size", size)
                .param("sort", sort)
                .get();
    }

    @McpTool(name = "listUserPayments", description = "List installment payment attempts associated with an existing customer. "
            + "Sort fields are createdAt, paidAt, amount, status, method, id. Defaults to createdAt desc.")
    public String listUserPayments(
            @McpToolParam(description = "user ID", required = true) Long id,
            @McpToolParam(description = "SUCCESSFUL, FAILED, PENDING", required = false) String status,
            @McpToolParam(description = "WALLET, BANK_TRANSFER, CARD", required = false) String method,
            @McpToolParam(description = "Zero-based page number", required = false) Integer page,
            @McpToolParam(description = "Page size, from 1 to 100", required = false) Integer size,
            @McpToolParam(description = "Field and optional direction, e.g. id,desc", required = false) String sort) {
        return client.request("/users/{id}/payments", id)
                .param("status", status)
                .param("method", method)
                .param("page", page)
                .param("size", size)
                .param("sort", sort)
                .get();
    }

    @McpTool(name = "listOverdueInstallments", description = "List installments with a positive balance and due dates before today in UTC. "
            + "Sort fields are dueDate, amount, paidAmount, status, id. Defaults to dueDate asc.")
    public String listOverdueInstallments(
            @McpToolParam(description = "user ID", required = true) Long id,
            @McpToolParam(description = "UNPAID, PARTIALLY_PAID, PAID", required = false) String status,
            @McpToolParam(description = "Zero-based page number", required = false) Integer page,
            @McpToolParam(description = "Page size, from 1 to 100", required = false) Integer size,
            @McpToolParam(description = "Field and optional direction, e.g. id,desc", required = false) String sort) {
        return client.request("/users/{id}/installments/overdue", id)
                .param("status", status)
                .param("page", page)
                .param("size", size)
                .param("sort", sort)
                .get();
    }

    @McpTool(name = "getNextInstallment", description = "Get the earliest installment with a positive remaining amount due today or later in UTC. A tie is resolved by installment ID.")
    public String getNextInstallment(
            @McpToolParam(description = "user ID", required = true) Long id) {
        return client.request("/users/{id}/installments/next", id).get();
    }

    @McpTool(name = "listUserCredits", description = "List credit facilities for an existing customer with purchase credit and installment debt totals. "
            + "Sort fields are id, activatedAt, allocatedAmount, availableAmount, status. Defaults to id asc.")
    public String listUserCredits(
            @McpToolParam(description = "user ID", required = true) Long id,
            @McpToolParam(description = "ACTIVE, CLOSED", required = false) String status,
            @McpToolParam(description = "Zero-based page number", required = false) Integer page,
            @McpToolParam(description = "Page size, from 1 to 100", required = false) Integer size,
            @McpToolParam(description = "Field and optional direction, e.g. id,desc", required = false) String sort) {
        return client.request("/users/{id}/credits", id)
                .param("status", status)
                .param("page", page)
                .param("size", size)
                .param("sort", sort)
                .get();
    }

    @McpTool(name = "getPurchase", description = "Get a purchase record and its merchant, credit facility, amount and status.")
    public String getPurchase(
            @McpToolParam(description = "purchase ID", required = true) Long id) {
        return client.request("/purchases/{id}", id).get();
    }

    @McpTool(name = "getPayment", description = "Get a payment attempt with its status, method and recorded failure reason.")
    public String getPayment(
            @McpToolParam(description = "payment ID", required = true) Long id) {
        return client.request("/payments/{id}", id).get();
    }

    @McpTool(name = "searchMerchants", description = "Search merchants by literal name substring, exact category or status. Text matching is case-insensitive. "
            + "Sort fields are id, name, category, status, code. Defaults to id asc.")
    public String searchMerchants(
            @McpToolParam(description = "Case-insensitive literal name substring", required = false) String name,
            @McpToolParam(description = "Case-insensitive exact category", required = false) String category,
            @McpToolParam(description = "ACTIVE, INACTIVE", required = false) String status,
            @McpToolParam(description = "Zero-based page number", required = false) Integer page,
            @McpToolParam(description = "Page size, from 1 to 100", required = false) Integer size,
            @McpToolParam(description = "Field and optional direction, e.g. id,desc", required = false) String sort) {
        return client.request("/merchants")
                .param("name", name)
                .param("category", category)
                .param("status", status)
                .param("page", page)
                .param("size", size)
                .param("sort", sort)
                .get();
    }

    @McpTool(name = "getMerchant", description = "Get a merchant's name, category, address and contract status.")
    public String getMerchant(
            @McpToolParam(description = "merchant ID", required = true) Long id) {
        return client.request("/merchants/{id}", id).get();
    }

    @McpTool(name = "listFinanciers", description = "List financial providers and optionally filter by provider status. "
            + "Sort fields are id, name, code, status. Defaults to id asc.")
    public String listFinanciers(
            @McpToolParam(description = "ACTIVE, INACTIVE", required = false) String status,
            @McpToolParam(description = "Zero-based page number", required = false) Integer page,
            @McpToolParam(description = "Page size, from 1 to 100", required = false) Integer size,
            @McpToolParam(description = "Field and optional direction, e.g. id,desc", required = false) String sort) {
        return client.request("/financiers")
                .param("status", status)
                .param("page", page)
                .param("size", size)
                .param("sort", sort)
                .get();
    }

    @McpTool(name = "getCreditFacility", description = "Get a facility and its allocated, available and spent credit, principal, repaid amount, outstanding debt and overdue debt.")
    public String getCreditFacility(
            @McpToolParam(description = "credit ID", required = true) Long id) {
        return client.request("/credits/{id}", id).get();
    }

    @McpTool(name = "listCreditInstallments", description = "List a facility's installment schedule and each installment's remaining amount and live overdue flag. "
            + "Sort fields are installmentNumber, dueDate, amount, paidAmount, status, id. Defaults to installmentNumber asc.")
    public String listCreditInstallments(
            @McpToolParam(description = "credit ID", required = true) Long id,
            @McpToolParam(description = "UNPAID, PARTIALLY_PAID, PAID", required = false) String status,
            @McpToolParam(description = "Zero-based page number", required = false) Integer page,
            @McpToolParam(description = "Page size, from 1 to 100", required = false) Integer size,
            @McpToolParam(description = "Field and optional direction, e.g. id,desc", required = false) String sort) {
        return client.request("/credits/{id}/installments", id)
                .param("status", status)
                .param("page", page)
                .param("size", size)
                .param("sort", sort)
                .get();
    }

    @McpTool(name = "getCreditApplication", description = "Get the application decision and rejection reason when applicable.")
    public String getCreditApplication(
            @McpToolParam(description = "credit application ID", required = true) Long id) {
        return client.request("/credit-applications/{id}", id).get();
    }
}
