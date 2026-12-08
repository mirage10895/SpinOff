package fr.eseo.dis.amiaudluc.spinoffapp.utils;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class StatUtils {

    /**
     * Number of billed actors kept per title when computing the top actor: TMDB returns the cast
     * in billing order, so only the first names matter. Counting the whole cast would let
     * background actors rank as the most frequent.
     */
    public static final int BILLED_ACTORS_LIMIT = 10;

    private StatUtils() {
        // unused
    }

    /**
     * Rework stats so that only values above the threshold are kept.
     * The threshold is computed dynamically based on the number of entries.
     * Values below the threshold are put in an "others" entry
     *
     * @param stats the computed stats
     */
    public static List<Map.Entry<String, Integer>> topNWithOther(
            Map<String, Integer> stats,
            int maxN
    ) {
        List<Map.Entry<String, Integer>> sorted = stats.entrySet()
                .stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .collect(Collectors.toList());

        int total = sorted.stream().mapToInt(Map.Entry::getValue).sum();

        List<Map.Entry<String, Integer>> result = new ArrayList<>();
        int otherSum = 0;

        for (int i = 0; i < sorted.size(); i++) {
            double percentage = (double) sorted.get(i).getValue() / total;

            if (i < maxN && percentage >= 0.03) { // keep if ≥ 3%
                result.add(sorted.get(i));
            } else {
                otherSum += sorted.get(i).getValue();
            }
        }

        if (otherSum > 0) {
            result.add(new AbstractMap.SimpleEntry<>("Other", otherSum));
        }

        return result;
    }

    /**
     * Returns the most frequent entry of the map, or an empty entry ("" / 0) when the map is
     * empty. Ties are resolved arbitrarily.
     *
     * @param counts the computed counts, keyed by the value to rank
     */
    public static Map.Entry<String, Integer> topEntry(Map<String, Integer> counts) {
        return counts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElseGet(() -> Map.entry("", 0));
    }

    public static double computeMedian(List<Double> ratings) {
        return ratings.size() % 2 == 0
                ? (ratings.get(ratings.size() / 2) + ratings.get(ratings.size() / 2 - 1)) / 2
                : ratings.get(ratings.size() / 2);
    }

    /**
     * Splits a comma separated value (genres, actors, directors, countries…) into its trimmed,
     * non-empty values, without duplicates.
     *
     * @param commaSeparatedString the raw column value
     */
    public static Set<String> extractTrimmedValues(String commaSeparatedString) {
        return extractTrimmedValues(commaSeparatedString, Integer.MAX_VALUE);
    }

    /**
     * Same as {@link #extractTrimmedValues(String)} but keeps at most {@code maxValues} values,
     * in the order of the source string.
     *
     * @param commaSeparatedString the raw column value
     * @param maxValues            the maximum number of values to keep
     */
    public static Set<String> extractTrimmedValues(String commaSeparatedString, int maxValues) {
        if (commaSeparatedString == null || commaSeparatedString.isEmpty() || maxValues <= 0) {
            return Set.of();
        }
        return Arrays.stream(commaSeparatedString.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .limit(maxValues)
                .collect(Collectors.toUnmodifiableSet());
    }

    public static void fillMapCount(Map<String, Integer> previousValue, Set<String> values) {
        if (values == null || values.isEmpty()) {
            return;
        }
        for (String value : values) {
            String trim = value.trim();
            int orDefault = Optional.ofNullable(previousValue.getOrDefault(trim, 0)).orElse(0);
            previousValue.put(trim, orDefault + 1);
        }
    }
}
