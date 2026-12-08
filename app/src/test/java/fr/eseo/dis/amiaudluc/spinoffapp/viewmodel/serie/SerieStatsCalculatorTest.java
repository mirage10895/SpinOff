package fr.eseo.dis.amiaudluc.spinoffapp.viewmodel.serie;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.List;

import fr.eseo.dis.amiaudluc.spinoffapp.database.dao.model.SerieDatabase;

/**
 * Unit tests of the library "Tops" computed from the series table.
 */
public class SerieStatsCalculatorTest {

    @Test
    public void tops_pickTheMostFrequentCombinationActorDirectorAndCountry() {
        SerieStats stats = SerieStatsCalculator.calculate(
                List.of(
                        serie(1, true, "Drama,Crime", "Bryan Cranston,Aaron Paul", "Vince Gilligan", "United States of America"),
                        serie(2, true, "Drama,Crime", "Bryan Cranston,Anna Gunn", "Vince Gilligan", "United States of America"),
                        serie(3, true, "Comedy", "Ted Danson", "Michael Schur", "United States of America")),
                List.of(),
                List.of());

        assertEquals("Drama,Crime", stats.getTopCombination());
        assertEquals(2, stats.getTopCombinationCount());
        assertEquals("Bryan Cranston", stats.getTopActor());
        assertEquals(2, stats.getTopActorCount());
        assertEquals("Vince Gilligan", stats.getTopDirector());
        assertEquals(2, stats.getTopDirectorCount());
        assertEquals("United States of America", stats.getTopOrigin());
        assertEquals(3, stats.getTopOriginCount());
        assertEquals(3, stats.getTotalSeries());
    }

    @Test
    public void watchlistSeriesDoNotFeedTheTops() {
        SerieStats stats = SerieStatsCalculator.calculate(
                List.of(serie(1, false, "Drama", "Bryan Cranston", "Vince Gilligan", "United States of America")),
                List.of(),
                List.of());

        assertEquals("", stats.getTopCombination());
        assertEquals(0, stats.getTopCombinationCount());
        assertEquals("", stats.getTopActor());
        assertEquals(0, stats.getTopActorCount());
        assertEquals("", stats.getTopDirector());
        assertEquals(0, stats.getTopDirectorCount());
        assertEquals("", stats.getTopOrigin());
        assertEquals(0, stats.getTopOriginCount());
        assertEquals(1, stats.getWatchlistCount());
    }

    @Test
    public void topActor_onlyCountsTheBilledCastOfEachSerie() {
        String billedCast = "Lead One,Lead Two,Lead Three,Lead Four,Lead Five,"
                + "Lead Six,Lead Seven,Lead Eight,Lead Nine,Lead Ten";

        SerieStats stats = SerieStatsCalculator.calculate(
                List.of(
                        serie(1, true, null, billedCast + ",Background Actor", null, null),
                        serie(2, true, null, billedCast + ",Background Actor", null, null),
                        serie(3, true, null, "Lead One,Background Actor", null, null)),
                List.of(),
                List.of());

        // "Background Actor" is billed 11th in the first two series, so it is only counted once;
        // without the billed-cast limit it would outrank the lead with three appearances.
        assertEquals("Lead One", stats.getTopActor());
        assertEquals(3, stats.getTopActorCount());
    }

    private static SerieDatabase serie(int id, boolean watched, String genres, String actors,
                                       String directors, String countries) {
        SerieDatabase serie = new SerieDatabase();
        serie.setId(id);
        serie.setWatched(watched);
        serie.setGenres(genres);
        serie.setActors(actors);
        serie.setDirectors(directors);
        serie.setProductionCountries(countries);
        return serie;
    }
}
