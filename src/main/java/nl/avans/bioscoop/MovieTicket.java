package nl.avans.bioscoop;

public class MovieTicket {

    private int rowNr;
    private int seatNr;
    private boolean isPremium;
    private MovieScreening movieScreening;

    public MovieTicket(MovieScreening movieScreening, boolean isPremiumReservation,
                       int seatRow, int seatNr) {
        this.movieScreening = movieScreening;
        this.isPremium = isPremiumReservation;
        this.rowNr = seatRow;
        this.seatNr = seatNr;
    }

    public boolean isPremiumTicket() {
        return isPremium;
    }

    public MovieScreening getMovieScreening() {
        return movieScreening;
    }

    public int getRowNr() {
        return rowNr;
    }

    public int getSeatNr() {
        return seatNr;
    }

    /**
     * Returns the base price of this ticket (excluding discounts).
     * Premium surcharge is NOT included here — it is applied in Order.calculatePrice().
     */
    public double getPrice() {
        return movieScreening.getPricePerSeat();
    }

    @Override
    public String toString() {
        return "MovieTicket{row=" + rowNr
                + ", seat=" + seatNr
                + ", premium=" + isPremium
                + ", screening=" + movieScreening.toString() + "}";
    }
}
