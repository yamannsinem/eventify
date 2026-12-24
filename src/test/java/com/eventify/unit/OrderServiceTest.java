package com.eventify.unit;

import com.eventify.event.Artist;
import com.eventify.event.Category;
import com.eventify.event.Event;
import com.eventify.event.Venue;
import com.eventify.order.Coupon;
import com.eventify.order.CouponException;
import com.eventify.order.CouponService;
import com.eventify.order.OrderService;
import com.eventify.order.Payment;
import com.eventify.order.PaymentMethod;
import com.eventify.order.PaymentRepository;
import com.eventify.order.PaymentStatus;
import com.eventify.order.TicketOrder;
import com.eventify.order.TicketOrderRepository;
import com.eventify.ticket.Ticket;
import com.eventify.ticket.TicketException;
import com.eventify.ticket.TicketRepository;
import com.eventify.ticket.TicketService;
import com.eventify.ticket.TicketStatus;
import com.eventify.user.Role;
import com.eventify.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("OrderService birim testleri")
class OrderServiceTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 22, 12, 0);
    private static final String EMAIL = "musteri@eventify.local";

    @Mock
    private TicketService ticketService;

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private TicketOrderRepository orderRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private CouponService couponService;

    private OrderService orderService;

    private final User organizer = new User("Organizatör", "org@eventify.local", "hash", Role.ORGANIZER);
    private final User customer = new User("Müşteri", EMAIL, "hash", Role.USER);

    @BeforeEach
    void setUp() {
        orderService = new OrderService(ticketService, ticketRepository, orderRepository, paymentRepository, couponService);
        when(ticketService.now()).thenReturn(NOW);
        when(orderRepository.save(any(TicketOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    @DisplayName("Ayırma süresi dolmuşsa ödeme yapılamaz ve sipariş oluşmaz")
    @Tag("F-13")
    void checkout_withoutActiveHold_isRejected() {
        when(ticketService.heldTickets(1L, EMAIL)).thenReturn(List.of());

        assertThrows(TicketException.class, () -> orderService.checkout(1L, EMAIL, null));
        verify(orderRepository, never()).save(any());
        verify(paymentRepository, never()).save(any());
    }

    @Test
    @DisplayName("Ödeme biletleri tekil kodla aktif yapar, sipariş ve kart ödemesi kaydeder")
    @Tag("F-13")
    @Tag("F-23")
    void checkout_paysTicketsAndCreatesOrderAndPayment() {
        Event event = event(300);
        List<Ticket> held = List.of(held(event, "A1"), held(event, "A2"));
        when(ticketService.heldTickets(1L, EMAIL)).thenReturn(held);

        TicketOrder order = orderService.checkout(1L, EMAIL, "");

        assertEquals(600, order.getSubtotal());
        assertEquals(0, order.getDiscount());
        assertEquals(600, order.getTotal());
        assertEquals(2, order.getTicketCount());
        assertTrue(held.stream().allMatch(ticket -> ticket.getStatus() == TicketStatus.PAID));
        assertTrue(held.stream().allMatch(ticket -> ticket.getTicketOrder() == order));
        assertTrue(held.get(0).getCode().startsWith("EVT-"));
        assertNotEquals(held.get(0).getCode(), held.get(1).getCode());

        ArgumentCaptor<Payment> payment = ArgumentCaptor.forClass(Payment.class);
        verify(paymentRepository).save(payment.capture());
        assertEquals(600, payment.getValue().getAmount());
        assertEquals(PaymentMethod.CARD, payment.getValue().getMethod());
        assertEquals(PaymentStatus.COMPLETED, payment.getValue().getStatus());
        assertTrue(payment.getValue().getReference().startsWith("PAY-"));
        assertSame(payment.getValue(), order.getPayment());
    }

    @Test
    @DisplayName("Geçerli kupon her bilete yüzde indirim uygular ve kullanım sayısını artırır")
    @Tag("F-22")
    @Tag("F-23")
    void checkout_withCoupon_appliesDiscount() {
        Event event = event(300);
        List<Ticket> held = List.of(held(event, "A1"), held(event, "A2"));
        Coupon coupon = coupon("KIS25", 25);
        when(ticketService.heldTickets(1L, EMAIL)).thenReturn(held);
        when(couponService.findUsable("kis25", 600)).thenReturn(coupon);

        TicketOrder order = orderService.checkout(1L, EMAIL, "kis25");

        assertEquals(600, order.getSubtotal());
        assertEquals(150, order.getDiscount());
        assertEquals(450, order.getTotal());
        assertEquals(225, held.get(0).getPaidPrice());
        assertEquals(1, coupon.getUsedCount());
        assertEquals(450, order.getPayment().getAmount());
    }

    @Test
    @DisplayName("Kupon indirimi her bilette tam liraya aşağı yuvarlanır")
    @Tag("F-22")
    void checkout_withCoupon_roundsDiscountDownPerTicket() {
        Event event = event(333);
        List<Ticket> held = List.of(held(event, "A1"), held(event, "A2"), held(event, "A3"));
        when(ticketService.heldTickets(1L, EMAIL)).thenReturn(held);
        when(couponService.findUsable("YUZDE15", 999)).thenReturn(coupon("YUZDE15", 15));

        TicketOrder order = orderService.checkout(1L, EMAIL, "YUZDE15");

        assertEquals(284, held.get(0).getPaidPrice());
        assertEquals(852, order.getTotal());
        assertEquals(147, order.getDiscount());
    }

    @Test
    @DisplayName("Geçersiz kuponla ödeme yapılmaz, koltuklar ayrılmış kalır")
    @Tag("F-22")
    void checkout_withInvalidCoupon_keepsHold() {
        Event event = event(300);
        List<Ticket> held = List.of(held(event, "A1"));
        when(ticketService.heldTickets(1L, EMAIL)).thenReturn(held);
        when(couponService.findUsable("YOK", 300)).thenThrow(new CouponException("Kupon kodu geçersiz."));

        assertThrows(CouponException.class, () -> orderService.checkout(1L, EMAIL, "YOK"));
        assertEquals(TicketStatus.HELD, held.get(0).getStatus());
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("Ücretsiz etkinlikte ödeme 0 TL ve Ücretsiz yöntemiyle kaydedilir")
    @Tag("F-23")
    void checkout_freeEvent_recordsFreePayment() {
        Event event = event(0);
        when(ticketService.heldTickets(1L, EMAIL)).thenReturn(List.of(held(event, "B3")));

        TicketOrder order = orderService.checkout(1L, EMAIL, null);

        assertEquals(0, order.getPayment().getAmount());
        assertEquals(PaymentMethod.FREE, order.getPayment().getMethod());
    }

    @Test
    @DisplayName("Bilet iptalinde indirimli tutar iade edilir, son bilet de iptal edilince ödeme tamamen iade olur")
    @Tag("F-14")
    @Tag("F-23")
    void cancelTicket_refundsPaidPrice() {
        Event event = event(300);
        Ticket first = held(event, "A1");
        Ticket second = held(event, "A2");
        TicketOrder order = new TicketOrder(customer, event, List.of(first, second), coupon("HOSGELDIN10", 10), NOW);
        first.markPaid("EVT-1", order, NOW);
        second.markPaid("EVT-2", order, NOW);
        Payment payment = new Payment(order, "PAY-1", NOW);
        when(ticketService.cancel(1L, EMAIL)).thenAnswer(invocation -> cancel(first));
        when(ticketService.cancel(2L, EMAIL)).thenAnswer(invocation -> cancel(second));

        orderService.cancelTicket(1L, EMAIL);

        assertEquals(270, payment.getRefundedAmount());
        assertEquals(PaymentStatus.PARTIALLY_REFUNDED, payment.getStatus());

        orderService.cancelTicket(2L, EMAIL);

        assertEquals(540, payment.getRefundedAmount());
        assertEquals(PaymentStatus.REFUNDED, payment.getStatus());
    }

    @Test
    @DisplayName("Siparişi olmayan eski bilet iptal edilince ödeme kaydına dokunulmaz")
    @Tag("F-14")
    void cancelTicket_withoutOrder_onlyCancels() {
        Ticket ticket = held(event(300), "C1");
        ticket.markPaid("EVT-ESKI", NOW);
        when(ticketService.cancel(3L, EMAIL)).thenAnswer(invocation -> cancel(ticket));

        Ticket result = orderService.cancelTicket(3L, EMAIL);

        assertEquals(TicketStatus.CANCELLED, result.getStatus());
        assertEquals(300, result.getPaidPrice());
    }

    private Ticket cancel(Ticket ticket) {
        ticket.cancel(NOW);
        return ticket;
    }

    private Ticket held(Event event, String seat) {
        return new Ticket(event, customer, seat, NOW, NOW.plusMinutes(10));
    }

    private Coupon coupon(String code, int percent) {
        return new Coupon(code, percent, 10, LocalDate.of(2027, 1, 31), NOW);
    }

    private Event event(int price) {
        return new Event("Hamlet", null, new Category("Tiyatro", "kategori-tiyatro.jpg"), new Artist("Kent Tiyatrosu", null),
                new Venue("Gar Sahnesi", "Ankara", 5, 10), organizer, NOW.plusDays(3), price);
    }
}
