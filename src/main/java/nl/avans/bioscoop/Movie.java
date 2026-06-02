package nl.avans.bioscoop;

import java.util.ArrayList;
import java.util.List;

public class Movie {

    private String title;
    private List<MovieScreening> screenings = new ArrayList<>();

    public Movie(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public void addScreening(MovieScreening screening) {
        screenings.add(screening);
    }

    public List<MovieScreening> getScreenings() {
        return screenings;
    }

    @Override
    public String toString() {
        return "Movie{title='" + title + "'}";
    }
}
