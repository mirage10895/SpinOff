package fr.eseo.dis.amiaudluc.spinoffapp.viewmodel.movie;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.List;

import fr.eseo.dis.amiaudluc.spinoffapp.database.dao.model.MovieDatabase;

/**
 * Unit tests of the library "Tops" computed from the movie table.
 */
public class MovieStatsCalculatorTest {

    @Test
    public void tops_pickTheMostFrequentCombinationActorDirectorAndCountry() {
        MovieStats stats = MovieStatsCalculator.calculate(List.of(
                movie(1, true, "Action,Comedy", "Tom Hanks,Tim Allen", "John Lasseter", "United States of America"),
                movie(2, true, "Action,Comedy", "Tom Hanks,Karen Allen", "Steven Spielberg", "United States of America"),
                movie(3, true, "Drama", "Meryl Streep", "Steven Spielberg", "France"),
                // Watchlist entries never feed the statistics.
                movie(4, false, "Action,Comedy", "Tom Hanks,Meryl Streep", "Steven Spielberg", "France")));

        assertEquals("Action,Comedy", stats.getTopCombination());
        assertEquals(2, stats.getTopCombinationCount());
        assertEquals("Tom Hanks", stats.getTopActor());
        assertEquals(2, stats.getTopActorCount());
        assertEquals("Steven Spielberg", stats.getTopDirector());
        assertEquals(2, stats.getTopDirectorCount());
        assertEquals("United States of America", stats.getTopOrigin());
        assertEquals(2, stats.getTopOriginCount());
        assertEquals(3, stats.getTotalMovies());
        assertEquals(1, stats.getWatchlistCount());
    }

    @Test
    public void tops_areEmptyWhenTheLibraryHasNoWatchedMovie() {
        MovieStats stats = MovieStatsCalculator.calculate(List.of(
                movie(1, false, "Action", "Tom Hanks", "Steven Spielberg", "United States of America")));

        assertEquals("", stats.getTopCombination());
        assertEquals(0, stats.getTopCombinationCount());
        assertEquals("", stats.getTopActor());
        assertEquals(0, stats.getTopActorCount());
        assertEquals("", stats.getTopDirector());
        assertEquals(0, stats.getTopDirectorCount());
        assertEquals("", stats.getTopOrigin());
        assertEquals(0, stats.getTopOriginCount());
    }

    @Test
    public void topActor_onlyCountsTheBilledCastOfEachTitle() {
        String billedCast = "Lead One,Lead Two,Lead Three,Lead Four,Lead Five,"
                + "Lead Six,Lead Seven,Lead Eight,Lead Nine,Lead Ten";

        MovieStats stats = MovieStatsCalculator.calculate(List.of(
                movie(1, true, null, billedCast + ",Background Actor", null, null),
                movie(2, true, null, billedCast + ",Background Actor", null, null),
                movie(3, true, null, "Lead One,Background Actor", null, null)));

        // "Background Actor" is billed 11th in the first two titles, so it is only counted once;
        // without the billed-cast limit it would outrank the lead with three appearances.
        assertEquals("Lead One", stats.getTopActor());
        assertEquals(3, stats.getTopActorCount());
    }

    private static MovieDatabase movie(int id, boolean watched, String genres, String actors,
                                       String directors, String countries) {
        MovieDatabase movie = new MovieDatabase();
        movie.setId(id);
        movie.setWatched(watched);
        movie.setGenres(genres);
        movie.setActors(actors);
        movie.setDirectors(directors);
        movie.setProductionCountries(countries);
        return movie;
    }
}
