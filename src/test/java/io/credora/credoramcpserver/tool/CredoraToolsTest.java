package io.credora.credoramcpserver.tool;

import io.credora.credoramcpserver.config.BearerTokenInterceptor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class CredoraToolsTest {

    private static final String BASE = "http://localhost:8080";
    private static final String BODY = "{\"amount\":123.45}";
    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final CredoraTools tools = new CredoraTools(new CredoraClient(builder, new BearerTokenInterceptor(), BASE));

    @BeforeEach
    void authenticate() {
        var jwt = Jwt.withTokenValue("test-token").header("alg", "RS256").subject("test-user").build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, List.of()));
    }

    private void expectGet(String path) {
        server.expect(requestTo(BASE + "/api/v1" + path))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer test-token"))
                .andRespond(withSuccess(BODY, MediaType.APPLICATION_JSON));
    }

    @AfterEach
    void verifyRequests() {
        SecurityContextHolder.clearContext();
        server.verify();
    }

    @Test
    void omitsAbsentFiltersAndEscapesReservedCharacters() {
        expectGet("/merchants?name=A%20%26%20B%2B");
        assertEquals(BODY, tools.searchMerchants("A & B+", null, null, null, null, null));
    }

    @Test
    void requiresTokenBeforeSendingRequest() {
        SecurityContextHolder.clearContext();
        assertThrows(AuthenticationCredentialsNotFoundException.class, () -> tools.getUser(1L));
    }

    @Test
    void keepsPrivateResponseDetailsOutOfErrors() {
        server.expect(requestTo(BASE + "/api/v1/users/1")).andRespond(withBadRequest().body("private"));
        var error = assertThrows(IllegalStateException.class, () -> tools.getUser(1L));
        assertEquals("Credora Core returned HTTP 400", error.getMessage());
    }

    @Test
    void searchUsers() {
        expectGet("/users?userId=1&nationalId=SIM-0001&username=customer01&mobile=%2B46760677633&page=0&size=20&sort=id%2Cdesc");
        assertEquals(BODY, tools.searchUsers(1L, "SIM-0001", "customer01", "+46760677633", 0, 20, "id,desc"));
    }

    @Test
    void getUser() {
        expectGet("/users/1");
        assertEquals(BODY, tools.getUser(1L));
    }

    @Test
    void getUserWallet() {
        expectGet("/users/1/wallet");
        assertEquals(BODY, tools.getUserWallet(1L));
    }

    @Test
    void listWalletTransactions() {
        expectGet("/users/1/wallet/transactions?type=DEPOSIT&status=SUCCESSFUL&page=0&size=20&sort=id%2Cdesc");
        assertEquals(BODY, tools.listWalletTransactions(1L, "DEPOSIT", "SUCCESSFUL", 0, 20, "id,desc"));
    }

    @Test
    void listUserPurchases() {
        expectGet("/users/1/purchases?status=COMPLETED&merchantId=1&page=0&size=20&sort=id%2Cdesc");
        assertEquals(BODY, tools.listUserPurchases(1L, "COMPLETED", 1L, 0, 20, "id,desc"));
    }

    @Test
    void listUserPayments() {
        expectGet("/users/1/payments?status=SUCCESSFUL&method=WALLET&page=0&size=20&sort=id%2Cdesc");
        assertEquals(BODY, tools.listUserPayments(1L, "SUCCESSFUL", "WALLET", 0, 20, "id,desc"));
    }

    @Test
    void listOverdueInstallments() {
        expectGet("/users/1/installments/overdue?status=UNPAID&page=0&size=20&sort=id%2Cdesc");
        assertEquals(BODY, tools.listOverdueInstallments(1L, "UNPAID", 0, 20, "id,desc"));
    }

    @Test
    void getNextInstallment() {
        expectGet("/users/1/installments/next");
        assertEquals(BODY, tools.getNextInstallment(1L));
    }

    @Test
    void listUserCredits() {
        expectGet("/users/1/credits?status=ACTIVE&page=0&size=20&sort=id%2Cdesc");
        assertEquals(BODY, tools.listUserCredits(1L, "ACTIVE", 0, 20, "id,desc"));
    }

    @Test
    void getPurchase() {
        expectGet("/purchases/1");
        assertEquals(BODY, tools.getPurchase(1L));
    }

    @Test
    void getPayment() {
        expectGet("/payments/1");
        assertEquals(BODY, tools.getPayment(1L));
    }

    @Test
    void searchMerchants() {
        expectGet("/merchants?name=aurora&category=ELECTRONICS&status=ACTIVE&page=0&size=20&sort=id%2Cdesc");
        assertEquals(BODY, tools.searchMerchants("aurora", "ELECTRONICS", "ACTIVE", 0, 20, "id,desc"));
    }

    @Test
    void getMerchant() {
        expectGet("/merchants/1");
        assertEquals(BODY, tools.getMerchant(1L));
    }

    @Test
    void listFinanciers() {
        expectGet("/financiers?status=ACTIVE&page=0&size=20&sort=id%2Cdesc");
        assertEquals(BODY, tools.listFinanciers("ACTIVE", 0, 20, "id,desc"));
    }

    @Test
    void getCreditFacility() {
        expectGet("/credits/1");
        assertEquals(BODY, tools.getCreditFacility(1L));
    }

    @Test
    void listCreditInstallments() {
        expectGet("/credits/1/installments?status=UNPAID&page=0&size=20&sort=id%2Cdesc");
        assertEquals(BODY, tools.listCreditInstallments(1L, "UNPAID", 0, 20, "id,desc"));
    }

    @Test
    void getCreditApplication() {
        expectGet("/credit-applications/1");
        assertEquals(BODY, tools.getCreditApplication(1L));
    }
}
