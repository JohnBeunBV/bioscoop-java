package nl.avans.bioscoop;

import java.time.LocalDateTime;

public class MovieScreening {

    private LocalDateTime dateAndTime;
    private double pricePerSeat;
    private Movie movie;

    public MovieScreening(Movie movie, LocalDateTime dateAndTime, double pricePerSeat) {
        this.movie = movie;
        this.dateAndTime = dateAndTime;
        this.pricePerSeat = pricePerSeat;
        movie.addScreening(this);
    }

    public double getPricePerSeat() {
        return pricePerSeat;
    }

    public LocalDateTime getDateAndTime() {
        return dateAndTime;
    }

    public Movie getMovie() {
        return movie;
    }

    @Override
    public String toString() {
        return "MovieScreening{movie=" + movie.getTitle()
                + ", dateAndTime=" + dateAndTime
                + ", pricePerSeat=" + pricePerSeat + "}";
    }
}
