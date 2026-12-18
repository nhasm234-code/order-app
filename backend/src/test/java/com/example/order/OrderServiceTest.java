package com.example.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.doubleThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final String STUDENT_ID ="202310547";

    @Mock
    PaymentGateway gateway;

    @InjectMocks
    OrderService service;

    @Test
    void checkoutReturnsPaidWithCorrectTotal() {
        when(gateway.charge(STUDENT_ID, 60.0)).thenReturn(true);

        Order order = service.checkout(STUDENT_ID, 2, 30.0);

        assertEquals("PAID", order.getStatus());
        assertEquals(60.0, order.getTotal(), 0.001);
        verify(gateway).charge(STUDENT_ID, 60.0);
    }

    @Test
    void declinedPaymentReturnsFailed() {
        when(gateway.charge(STUDENT_ID, 60.0)).thenReturn(false);

        Order order = service.checkout(STUDENT_ID, 2, 30.0);

        assertEquals("FAILED", order.getStatus());
        verify(gateway).charge(STUDENT_ID, 60.0);
    }

    @Test
    void missingCustomerIdIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout(null, 1, 10.0));
        assertThrows(IllegalArgumentException.class, () -> service.checkout("", 1, 10.0));
        assertThrows(IllegalArgumentException.class, () -> service.checkout("   ", 1, 10.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void zeroQuantityIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout(STUDENT_ID, 0, 10.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void negativeQuantityIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout(STUDENT_ID, -1, 10.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void zeroUnitPriceIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout(STUDENT_ID, 1, 0.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void negativeUnitPriceIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout(STUDENT_ID, 1, -5.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void subtotalOfExactlyOneHundredGetsNoDiscount() {
        when(gateway.charge(STUDENT_ID, 100.0)).thenReturn(true);

        Order order = service.checkout(STUDENT_ID, 2, 50.0);

        assertEquals(100.0, order.getTotal(), 0.001);
        verify(gateway).charge(STUDENT_ID, 100.0);
    }

    @Test
    void subtotalJustAboveOneHundredGetsTenPercentDiscount() {
        when(gateway.charge(eq(STUDENT_ID), anyDouble())).thenReturn(true);

        Order order = service.checkout(STUDENT_ID, 1, 100.01);

        assertEquals(90.009, order.getTotal(), 0.001);
        verify(gateway).charge(eq(STUDENT_ID), doubleThat(amount -> Math.abs(amount - 90.009) < 0.001));
    }

    @Test
    void createdOrderCanBeFoundById() {
        when(gateway.charge(anyString(), anyDouble())).thenReturn(true);

        Order created = service.checkout(STUDENT_ID, 1, 10.0);

        assertEquals(created.getId(), service.findById(created.getId()).orElseThrow().getId());
    }
}
