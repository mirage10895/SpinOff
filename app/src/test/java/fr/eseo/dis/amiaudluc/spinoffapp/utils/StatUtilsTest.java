package fr.eseo.dis.amiaudluc.spinoffapp.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Map;
import java.util.Set;

/**
 * Unit tests of the aggregation helpers shared by the movie and series statistics.
 */
public class StatUtilsTest {

    @Test
    public void extractTrimmedValues_splitsTrimsAndDropsBlanks() {
        assertEquals(Set.of("Action", "Adventure", "Sci-Fi"),
                StatUtils.extractTrimmedValues("Action, Adventure ,Sci-Fi"));
    }

    @Test
    public void extractTrimmedValues_ignoresEmptyInput() {
        assertTrue(StatUtils.extractTrimmedValues(null).isEmpty());
        assertTrue(StatUtils.extractTrimmedValues("").isEmpty());
        assertTrue(StatUtils.extractTrimmedValues(" , ").isEmpty());
    }

    @Test
    public void extractTrimmedValues_stopsAtTheGivenLimit() {
        assertEquals(Set.of("A", "B"), StatUtils.extractTrimmedValues("A,B,C,D", 2));
    }

    @Test
    public void topEntry_returnsTheMostFrequentEntryOrAnEmptyOne() {
        assertEquals(Map.entry("Drama", 3), StatUtils.topEntry(Map.of("Drama", 3, "Comedy", 1)));
        assertEquals(Map.entry("", 0), StatUtils.topEntry(Map.of()));
    }
}
