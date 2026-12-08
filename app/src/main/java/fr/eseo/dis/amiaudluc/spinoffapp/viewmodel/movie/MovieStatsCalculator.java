package fr.eseo.dis.amiaudluc.spinoffapp.viewmodel.movie;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import fr.eseo.dis.amiaudluc.spinoffapp.database.dao.model.MovieDatabase;
import fr.eseo.dis.amiaudluc.spinoffapp.utils.StatUtils;

/**
 * Pure aggregation of the movie table into a {@link MovieStats}.
 * Stateless and side-effect free: it can run on any thread and be unit tested in isolation.
 */
public final class MovieStatsCalculator {

    private MovieStatsCalculator() {
        // utility class
    }

    public static MovieStats calculate(List<MovieDatabase> movies) {
        if (movies == null) return null;

        MovieStats stats = new MovieStats();
        int totalRuntimeMinutes = 0;
        int watchlistCount = 0;
        Map<String, Integer> genreCounts = new HashMap<>();
        Map<String, Integer> combinationCounts = new HashMap<>();
        Map<String, Integer> decadeCounts = new HashMap<>();
        List<Double> ratings = new ArrayList<>();
        Map<String, Integer> actorCounts = new HashMap<>();
        Map<String, Integer> directorCounts = new HashMap<>();
        Map<String, Integer> originCounts = new HashMap<>();
        Map<String, Integer> languageCounts = new HashMap<>();

        for (MovieDatabase movie : movies) {
            if (!movie.isWatched()) {
                watchlistCount++;
                continue;
            }

            int runtime = movie.getRuntime() != null ? movie.getRuntime() : 0;
            totalRuntimeMinutes += runtime;
            stats.setTotalMovies(stats.getTotalMovies() + 1);

            // Genres and Combinations
            if (movie.getGenres() != null && !movie.getGenres().isEmpty()) {
                String genresStr = movie.getGenres();
                StatUtils.fillMapCount(combinationCounts, Set.of(genresStr));
                StatUtils.fillMapCount(genreCounts, StatUtils.extractTrimmedValues(genresStr));
            }

            // Decades
            if (movie.getReleaseDate() != null) {
                int decadeStart = (movie.getReleaseDate().getYear() / 10) * 10;
                StatUtils.fillMapCount(decadeCounts, Set.of(decadeStart + "s"));
            }

            // Ratings
            if (movie.getVoteAverage() != null && movie.getVoteAverage() > 0) {
                ratings.add(movie.getVoteAverage());
            }

            // Actors (billed cast only)
            if (movie.getActors() != null && !movie.getActors().isEmpty()) {
                StatUtils.fillMapCount(actorCounts, StatUtils.extractTrimmedValues(
                        movie.getActors(), StatUtils.BILLED_ACTORS_LIMIT));
            }

            // Directors
            if (movie.getDirectors() != null && !movie.getDirectors().isEmpty()) {
                StatUtils.fillMapCount(directorCounts, StatUtils.extractTrimmedValues(movie.getDirectors()));
            }

            // Production countries
            if (movie.getProductionCountries() != null && !movie.getProductionCountries().isEmpty()) {
                StatUtils.fillMapCount(originCounts, StatUtils.extractTrimmedValues(movie.getProductionCountries()));
            }

            // Language
            if (movie.getOriginalLanguage() != null) {
                StatUtils.fillMapCount(languageCounts, Set.of(movie.getOriginalLanguage().toUpperCase(Locale.ROOT)));
            }
        }

        stats.setTotalRuntime(totalRuntimeMinutes);
        stats.setWatchlistCount(watchlistCount);

        // Process Genres
        if (!genreCounts.isEmpty()) {
            stats.setTopGenres(StatUtils.topNWithOther(genreCounts, 8));
            stats.setTopGenre(stats.getTopGenres().get(0).getKey());
        }

        // Process Combinations
        if (!combinationCounts.isEmpty()) {
            Map.Entry<String, Integer> top = StatUtils.topEntry(combinationCounts);
            stats.setTopCombination(top.getKey());
            stats.setTopCombinationCount(top.getValue());
        }

        // Process Decades
        if (!decadeCounts.isEmpty()) {
            stats.setTopDecades(StatUtils.topNWithOther(decadeCounts, 8));
            stats.setTopDecade(stats.getTopDecades().get(0).getKey());
        }

        // Process Ratings
        if (!ratings.isEmpty()) {
            Collections.sort(ratings);
            stats.setMeanRating(ratings.stream().mapToDouble(d -> d).average().orElse(0.0));
            stats.setMedianRating(StatUtils.computeMedian(ratings));
        }

        // Process Actors & Directors
        if (!actorCounts.isEmpty()) {
            stats.setTopActors(StatUtils.topNWithOther(actorCounts, 5));
            Map.Entry<String, Integer> top = StatUtils.topEntry(actorCounts);
            stats.setTopActor(top.getKey());
            stats.setTopActorCount(top.getValue());
        }
        if (!directorCounts.isEmpty()) {
            stats.setTopDirectors(StatUtils.topNWithOther(directorCounts, 5));
            Map.Entry<String, Integer> top = StatUtils.topEntry(directorCounts);
            stats.setTopDirector(top.getKey());
            stats.setTopDirectorCount(top.getValue());
        }

        // Process Origins & Languages
        if (!originCounts.isEmpty()) {
            stats.setTopOrigins(originCounts.entrySet().stream()
                    .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                    .collect(Collectors.toList()));
            Map.Entry<String, Integer> top = StatUtils.topEntry(originCounts);
            stats.setTopOrigin(top.getKey());
            stats.setTopOriginCount(top.getValue());
        }
        if (!languageCounts.isEmpty()) {
            stats.setTopLanguages(StatUtils.topNWithOther(languageCounts, 5));
            stats.setTopLanguage(stats.getTopLanguages().get(0).getKey());
        }

        return stats;
    }
}
