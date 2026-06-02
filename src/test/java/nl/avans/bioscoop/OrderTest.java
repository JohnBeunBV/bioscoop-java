package nl.avans.bioscoop;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Order.calculatePrice() using the Path Testing method.
 *
 * ──────────────────────────────────────────────────────────────────
 * CONTROL-FLOW GRAPH for calculatePrice()
 * ──────────────────────────────────────────────────────────────────
 *
 *   N1 (START)
 *    │
 *    ▼
 *   N2 [tickets empty?]
 *    │ YES → N_END (return 0)
 *    │ NO
 *    ▼
 *   N3 [isStudentOrder OR isWeekday?]
 *    │ YES → N4 [calculateWithSecondTicketFree]  → N_END
 *    │ NO
 *    ▼
 *   N5 [sumAllTickets]
 *    │
 *    ▼
 *   N6 [tickets.size() >= 6?]
 *    │ YES → N7 [apply 10% discount] → N_END
 *    │ NO  → N_END
 *
 * Cyclomatic Complexity V(G) = E – N + 2 = 8 – 7 + 2 = 3  (3 predicates → 3+1=4 independent paths minimum)
 *
 * INDEPENDENT PATHS (basis set):
 *   Path 1: N1 → N2(empty) → N_END
 *   Path 2: N1 → N2 → N3(student/weekday YES) → N4 → N_END
 *   Path 3: N1 → N2 → N3(NO) → N5 → N6(NO group) → N_END
 *   Path 4: N1 → N2 → N3(NO) → N5 → N6(YES group) → N7 → N_END
 *
 * For Path 2 we derive sub-paths:
 *   2a – student order, any day
 *   2b – non-student, weekday (Mon–Thu)
 *   2c – premium tickets, second ticket free
 * ──────────────────────────────────────────────────────────────────
 */
class OrderTest {

    // Reusable screening helpers
    private static final double BASE_PRICE = 10.00;

    // Monday = weekday, Saturday = weekend
    private static final LocalDateTime MONDAY    = LocalDateTime.of(2024, 3, 4, 20, 0);  // Mon
    private static final LocalDateTime TUESDAY   = LocalDateTime.of(2024, 3, 5, 20, 0);  // Tue
    private static final LocalDateTime WEDNESDAY = LocalDateTime.of(2024, 3, 6, 20, 0);  // Wed
    private static final LocalDateTime THURSDAY  = LocalDateTime.of(2024, 3, 7, 20, 0);  // Thu
    private static final LocalDateTime SATURDAY  = LocalDateTime.of(2024, 3, 9, 20, 0);  // Sat
    private static final LocalDateTime SUNDAY    = LocalDateTime.of(2024, 3, 10, 20, 0); // Sun

    private Movie movie;

    @BeforeEach
    void setUp() {
        movie = new Movie("Testfilm");
    }

    /** Helper: create a screening on the given date/time */
    private MovieScreening screening(LocalDateTime dt) {
        return new MovieScreening(movie, dt, BASE_PRICE);
    }

    /** Helper: add n standard tickets to order */
    private void addTickets(Order order, MovieScreening s, int count) {
        for (int i = 1; i <= count; i++) {
            order.addSeatReservation(new MovieTicket(s, false, i, i));
        }
    }

    /** Helper: add n premium tickets to order */
    private void addPremiumTickets(Order order, MovieScreening s, int count) {
        for (int i = 1; i <= count; i++) {
            order.addSeatReservation(new MovieTicket(s, true, i, i));
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PATH 1 – empty order
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Path 1 – Lege bestelling geeft prijs 0")
    void path1_emptyOrderReturnsZero() {
        Order order = new Order(1, false);
        assertEquals(0.0, order.calculatePrice(), 0.001);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PATH 2a – student order, every 2nd ticket free (weekend)
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Path 2a – Student, 1 ticket – betaalt volle prijs")
    void path2a_student_oneTicket() {
        Order order = new Order(2, true);
        addTickets(order, screening(SATURDAY), 1);
        // 1 ticket → €10
        assertEquals(10.0, order.calculatePrice(), 0.001);
    }

    @Test
    @DisplayName("Path 2a – Student, 2 tickets – 2e gratis")
    void path2a_student_twoTickets_secondFree() {
        Order order = new Order(3, true);
        addTickets(order, screening(SATURDAY), 2);
        // ticket 1 = €10, ticket 2 = gratis → €10
        assertEquals(10.0, order.calculatePrice(), 0.001);
    }

    @Test
    @DisplayName("Path 2a – Student, 3 tickets – 2e gratis, 3e betaald")
    void path2a_student_threeTickets() {
        Order order = new Order(4, true);
        addTickets(order, screening(SATURDAY), 3);
        // ticket 1 = €10, 2 = gratis, 3 = €10 → €20
        assertEquals(20.0, order.calculatePrice(), 0.001);
    }

    @Test
    @DisplayName("Path 2a – Student, 6 tickets – 3 gratis (géén groepskorting voor studenten)")
    void path2a_student_sixTickets_noGroupDiscount() {
        Order order = new Order(5, true);
        addTickets(order, screening(SATURDAY), 6);
        // tickets 1,3,5 betaald = 3 × €10 = €30 (student rules override weekend)
        assertEquals(30.0, order.calculatePrice(), 0.001);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PATH 2b – non-student, weekday (Mon–Thu), every 2nd ticket free
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Path 2b – Geen student, maandag, 2 tickets – 2e gratis")
    void path2b_nonStudent_monday_twoTickets_secondFree() {
        Order order = new Order(6, false);
        addTickets(order, screening(MONDAY), 2);
        assertEquals(10.0, order.calculatePrice(), 0.001);
    }

    @Test
    @DisplayName("Path 2b – Geen student, dinsdag, 4 tickets – 2e en 4e gratis")
    void path2b_nonStudent_tuesday_fourTickets() {
        Order order = new Order(7, false);
        addTickets(order, screening(TUESDAY), 4);
        // tickets 1,3 betaald → 2 × €10 = €20
        assertEquals(20.0, order.calculatePrice(), 0.001);
    }

    @Test
    @DisplayName("Path 2b – Geen student, woensdag, 1 ticket – volle prijs")
    void path2b_nonStudent_wednesday_oneTicket() {
        Order order = new Order(8, false);
        addTickets(order, screening(WEDNESDAY), 1);
        assertEquals(10.0, order.calculatePrice(), 0.001);
    }

    @Test
    @DisplayName("Path 2b – Geen student, donderdag, 6 tickets – weekdag overschrijft groepskorting")
    void path2b_nonStudent_thursday_sixTickets_weekdayOverridesGroupDiscount() {
        Order order = new Order(9, false);
        addTickets(order, screening(THURSDAY), 6);
        // 2nd-ticket-free rule applies: tickets 1,3,5 betaald = 3 × €10 = €30
        assertEquals(30.0, order.calculatePrice(), 0.001);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PATH 2c – premium tickets with second-ticket-free
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Path 2c – Student, 2 premium tickets – 2e gratis (ook geen premiumtoeslag)")
    void path2c_student_twoPremiumTickets_secondFree() {
        Order order = new Order(10, true);
        addPremiumTickets(order, screening(SATURDAY), 2);
        // ticket 1 = €10 + €2 premium = €12; ticket 2 = gratis
        assertEquals(12.0, order.calculatePrice(), 0.001);
    }

    @Test
    @DisplayName("Path 2c – Student, 2 premium + 2 standaard – 2e van elk gratis")
    void path2c_student_mixedTickets() {
        Order order = new Order(11, true);
        MovieScreening s = screening(SATURDAY);
        order.addSeatReservation(new MovieTicket(s, true, 1, 1));   // premium, idx 0 → betaald
        order.addSeatReservation(new MovieTicket(s, false, 1, 2));  // standaard, idx 1 → gratis
        order.addSeatReservation(new MovieTicket(s, true, 2, 1));   // premium, idx 2 → betaald
        order.addSeatReservation(new MovieTicket(s, false, 2, 2));  // standaard, idx 3 → gratis
        // betaald: €12 + €12 = €24
        assertEquals(24.0, order.calculatePrice(), 0.001);
    }

    @Test
    @DisplayName("Path 2c – Geen student, weekdag, 2 premium tickets – 2e gratis (ook geen €3 toeslag)")
    void path2c_nonStudent_weekday_twoPremiumTickets_secondFree() {
        Order order = new Order(12, false);
        addPremiumTickets(order, screening(MONDAY), 2);
        // ticket 1 = €10 + €3 = €13; ticket 2 = gratis
        assertEquals(13.0, order.calculatePrice(), 0.001);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PATH 3 – weekend, non-student, < 6 tickets, volle prijs
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Path 3 – Weekend, geen student, 1 ticket – volle prijs")
    void path3_weekend_nonStudent_oneTicket_fullPrice() {
        Order order = new Order(13, false);
        addTickets(order, screening(SATURDAY), 1);
        assertEquals(10.0, order.calculatePrice(), 0.001);
    }

    @Test
    @DisplayName("Path 3 – Weekend, geen student, 5 tickets – volle prijs (net onder grens)")
    void path3_weekend_nonStudent_fiveTickets_fullPrice() {
        Order order = new Order(14, false);
        addTickets(order, screening(SATURDAY), 5);
        assertEquals(50.0, order.calculatePrice(), 0.001);
    }

    @Test
    @DisplayName("Path 3 – Weekend, geen student, 2 premium tickets – volle prijs + toeslag")
    void path3_weekend_nonStudent_twoPremiumTickets() {
        Order order = new Order(15, false);
        addPremiumTickets(order, screening(SUNDAY), 2);
        // 2 × (€10 + €3) = €26
        assertEquals(26.0, order.calculatePrice(), 0.001);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PATH 4 – weekend, non-student, >= 6 tickets, 10% groepskorting
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Path 4 – Weekend, geen student, 6 tickets – 10% groepskorting")
    void path4_weekend_nonStudent_sixTickets_groupDiscount() {
        Order order = new Order(16, false);
        addTickets(order, screening(SATURDAY), 6);
        // 6 × €10 = €60 × 0.90 = €54
        assertEquals(54.0, order.calculatePrice(), 0.001);
    }

    @Test
    @DisplayName("Path 4 – Weekend, geen student, 10 tickets – 10% groepskorting")
    void path4_weekend_nonStudent_tenTickets_groupDiscount() {
        Order order = new Order(17, false);
        addTickets(order, screening(SATURDAY), 10);
        // 10 × €10 = €100 × 0.90 = €90
        assertEquals(90.0, order.calculatePrice(), 0.001);
    }

    @Test
    @DisplayName("Path 4 – Weekend, geen student, 6 premium tickets – groepskorting incl. premiumtoeslag")
    void path4_weekend_nonStudent_sixPremiumTickets_groupDiscountOnSurcharge() {
        Order order = new Order(18, false);
        addPremiumTickets(order, screening(SATURDAY), 6);
        // 6 × (€10 + €3) = 6 × €13 = €78 × 0.90 = €70.20
        assertEquals(70.20, order.calculatePrice(), 0.001);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // BOUNDARY / EDGE cases
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Grens – Vrijdag is GEEN weekdag (valt niet onder 2e ticket gratis)")
    void boundary_friday_isNotWeekday() {
        LocalDateTime friday = LocalDateTime.of(2024, 3, 8, 20, 0);
        Order order = new Order(19, false);
        addTickets(order, screening(friday), 2);
        // Vrijdag = weekend → volle prijs, 2 tickets < 6 → geen korting → €20
        assertEquals(20.0, order.calculatePrice(), 0.001);
    }

    @Test
    @DisplayName("Grens – Precies 6 tickets in weekend → groepskorting (grens inclusief)")
    void boundary_exactlySixTickets_triggersGroupDiscount() {
        Order order = new Order(20, false);
        addTickets(order, screening(SATURDAY), 6);
        assertEquals(54.0, order.calculatePrice(), 0.001);
    }

    @Test
    @DisplayName("Grens – 5 tickets in weekend → géén groepskorting")
    void boundary_fiveTickets_noGroupDiscount() {
        Order order = new Order(21, false);
        addTickets(order, screening(SATURDAY), 5);
        assertEquals(50.0, order.calculatePrice(), 0.001);
    }
}
