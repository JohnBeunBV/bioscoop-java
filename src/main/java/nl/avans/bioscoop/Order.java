package nl.avans.bioscoop;

import java.io.FileWriter;
import java.io.IOException;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a cinema ticket order.
 *
 * Price rules:
 *  1. Every 2nd ticket is FREE for students (any day) or for anyone on weekdays (Mon–Thu).
 *  2. In the weekend, non-students pay full price unless the order has >= 6 tickets → 10% group discount.
 *  3. Premium surcharge: +€2,- for students, +€3,- for non-students, applied per ticket BEFORE
 *     discounts so that a free ticket also has no premium cost and group discount reduces premium too.
 */
public class Order {

    private int orderNr;
    private boolean isStudentOrder;
    private List<MovieTicket> tickets = new ArrayList<>();

    // Premium surcharges
    private static final double STUDENT_PREMIUM_SURCHARGE  = 2.0;
    private static final double REGULAR_PREMIUM_SURCHARGE  = 3.0;
    private static final double GROUP_DISCOUNT_FACTOR      = 0.90; // 10% off
    private static final int    GROUP_DISCOUNT_MIN_TICKETS = 6;

    public Order(int orderNr, boolean isStudentOrder) {
        this.orderNr = orderNr;
        this.isStudentOrder = isStudentOrder;
    }

    public int getOrderNr() {
        return orderNr;
    }

    public boolean isStudentOrder() {
        return isStudentOrder;
    }

    public void addSeatReservation(MovieTicket ticket) {
        tickets.add(ticket);
    }

    public List<MovieTicket> getTickets() {
        return tickets;
    }

    // -------------------------------------------------------------------------
    // calculatePrice
    // -------------------------------------------------------------------------

    /**
     * Calculates the total price for this order.
     *
     * Decision logic (path-testing graph nodes):
     *
     * N1  START
     * N2  isStudentOrder OR weekday?
     *       YES → N3  every 2nd ticket free (1-based: tickets at index 1, 3, 5, … are free)
     *       NO  → N4  weekend, non-student
     * N3  sum tickets: odd-indexed (0, 2, 4…) pay; even-indexed (1, 3, 5…) are free
     *       → N6 RETURN
     * N4  total tickets >= 6?
     *       YES → N5  apply 10% group discount to all
     *       NO  → N6  full price
     * N5  → N6
     * N6  END / RETURN
     *
     * Premium surcharge per ticket is counted in basePrice before discount logic.
     */
    public double calculatePrice() {
        if (tickets.isEmpty()) {
            return 0.0;
        }

        // Determine the screening day from the first ticket (all tickets belong to one order / screening)
        DayOfWeek day = tickets.get(0).getMovieScreening().getDateAndTime().getDayOfWeek();
        boolean isWeekday = isWeekday(day);

        // Node N2: student or weekday → every 2nd ticket free
        if (isStudentOrder || isWeekday) {
            return calculateWithSecondTicketFree();
        }

        // Node N4: weekend, non-student
        double total = sumAllTickets();

        // Node N4 → N5: group discount?
        if (tickets.size() >= GROUP_DISCOUNT_MIN_TICKETS) {
            total *= GROUP_DISCOUNT_FACTOR;
        }

        return total;
    }

    /**
     * Every 2nd ticket (positions 2, 4, 6, … i.e. index 1, 3, 5, …) is free.
     */
    private double calculateWithSecondTicketFree() {
        double total = 0.0;
        for (int i = 0; i < tickets.size(); i++) {
            boolean isFreeTicket = (i % 2 == 1); // 2nd, 4th, 6th, …
            if (!isFreeTicket) {
                total += priceForTicket(tickets.get(i));
            }
        }
        return total;
    }

    /**
     * Sum of all tickets including premium surcharges.
     */
    private double sumAllTickets() {
        double total = 0.0;
        for (MovieTicket ticket : tickets) {
            total += priceForTicket(ticket);
        }
        return total;
    }

    /**
     * Base price for one ticket including the premium surcharge (before discounts).
     */
    private double priceForTicket(MovieTicket ticket) {
        double price = ticket.getPrice();
        if (ticket.isPremiumTicket()) {
            price += isStudentOrder ? STUDENT_PREMIUM_SURCHARGE : REGULAR_PREMIUM_SURCHARGE;
        }
        return price;
    }

    private boolean isWeekday(DayOfWeek day) {
        return day == DayOfWeek.MONDAY
                || day == DayOfWeek.TUESDAY
                || day == DayOfWeek.WEDNESDAY
                || day == DayOfWeek.THURSDAY;
    }

    // -------------------------------------------------------------------------
    // export
    // -------------------------------------------------------------------------

    public void export(TicketExportFormat exportFormat) {
        String content;
        String filename;

        switch (exportFormat) {
            case PLAINTEXT -> {
                content  = toPlainText();
                filename = "order_" + orderNr + ".txt";
            }
            case JSON -> {
                content  = toJson();
                filename = "order_" + orderNr + ".json";
            }
            default -> throw new IllegalArgumentException("Unknown export format: " + exportFormat);
        }

        writeToFile(filename, content);
    }

    private String toPlainText() {
        StringBuilder sb = new StringBuilder();
        sb.append("Order #").append(orderNr).append("\n");
        sb.append("Student order: ").append(isStudentOrder).append("\n");
        sb.append("Tickets:\n");
        for (MovieTicket t : tickets) {
            sb.append("  - ").append(t.toString()).append("\n");
        }
        sb.append(String.format("Total price: EUR %.2f%n", calculatePrice()));
        return sb.toString();
    }

    private String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"orderNr\": ").append(orderNr).append(",\n");
        sb.append("  \"isStudentOrder\": ").append(isStudentOrder).append(",\n");
        sb.append("  \"tickets\": [\n");
        for (int i = 0; i < tickets.size(); i++) {
            MovieTicket t = tickets.get(i);
            sb.append("    {\n");
            sb.append("      \"rowNr\": ").append(t.getRowNr()).append(",\n");
            sb.append("      \"seatNr\": ").append(t.getSeatNr()).append(",\n");
            sb.append("      \"isPremium\": ").append(t.isPremiumTicket()).append(",\n");
            sb.append("      \"movie\": \"").append(
                    escapeJson(t.getMovieScreening().getMovie().getTitle())).append("\",\n");
            sb.append("      \"screening\": \"").append(
                    t.getMovieScreening().getDateAndTime().toString()).append("\"\n");
            sb.append("    }");
            if (i < tickets.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("  ],\n");
        sb.append(String.format("  \"totalPrice\": %.2f%n", calculatePrice()).replace(",", "."));
        sb.append("}\n");
        return sb.toString();
    }

    private String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private void writeToFile(String filename, String content) {
        try (FileWriter writer = new FileWriter(filename)) {
            writer.write(content);
            System.out.println("Exported to file: " + filename);
        } catch (IOException e) {
            System.err.println("Failed to write export file: " + e.getMessage());
        }
    }

    @Override
    public String toString() {
        return "Order{orderNr=" + orderNr
                + ", isStudentOrder=" + isStudentOrder
                + ", tickets=" + tickets.size() + "}";
    }
}
