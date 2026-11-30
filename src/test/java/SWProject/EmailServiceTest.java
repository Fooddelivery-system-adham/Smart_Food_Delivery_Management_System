package SWProject;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class EmailServiceTest {

    private EmailService emailService;

    @BeforeEach
    void setUp() {
        emailService = spy(new EmailService());
    }

    @Test
    @DisplayName("Test null and empty recipient email handling")
    void testNullAndEmptyEmails() {

        assertFalse(emailService.sendOrderConfirmation(null, null));
        assertFalse(emailService.sendOrderConfirmation("   ", null));
        assertFalse(emailService.sendOrderCompletedEmail(null, 101));
        assertFalse(emailService.sendOrderCompletedEmail("", 101));

        verify(emailService, never())
                .sendMail(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Test successful order confirmation email")
    void testSendOrderConfirmationSuccess() {

        doReturn(true).when(emailService)
                .sendMail(anyString(), anyString(), anyString());

        Order order = new StandardOrder(
                101, 1, 10, "CONFIRMED", "Ramallah St",
                3.5, 30.0, 4.0, 2.0, 32.0,
                new ArrayList<>()
        );

        assertTrue(emailService.sendOrderConfirmation(
                "test@example.com", order));

        verify(emailService).sendMail(
                eq("test@example.com"),
                contains("101"),
                contains("INVOICE DETAILS"));
    }

    @Test
    @DisplayName("Test successful order completed email")
    void testSendOrderCompletedEmail() {

        doReturn(true).when(emailService)
                .sendMail(anyString(), anyString(), anyString());

        assertTrue(emailService.sendOrderCompletedEmail(
                "customer@example.com", 101));

        verify(emailService).sendMail(
                eq("customer@example.com"),
                contains("101"),
                contains("DELIVERED"));
    }

    @Test
    @DisplayName("Test failed email sending")
    void testEmailSendingFailure() {

        doReturn(false).when(emailService)
                .sendMail(anyString(), anyString(), anyString());

        Order order = new StandardOrder(
                101, 1, 10, "CONFIRMED", "Ramallah St",
                3.5, 30.0, 4.0, 2.0, 32.0,
                new ArrayList<>()
        );

        assertFalse(emailService.sendOrderConfirmation(
                "test@example.com", order));

        assertFalse(emailService.sendOrderCompletedEmail(
                "customer@example.com", 101));
    }
}