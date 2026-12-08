package fr.eseo.dis.amiaudluc.spinoffapp.viewmodel.movie;

import java.util.List;
import java.util.Map;

import fr.eseo.dis.amiaudluc.spinoffapp.viewmodel.stats.LibraryTops;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MovieStats implements LibraryTops {
    private int totalRuntime;
    private int totalMovies;
    private int watchlistCount;
    private String topGenre = "";
    private List<Map.Entry<String, Integer>> topGenres;
    private String topCombination = "";
    private int topCombinationCount;
    private String topDecade = "";
    private List<Map.Entry<String, Integer>> topDecades;
    private double meanRating;
    private double medianRating;
    private List<Map.Entry<String, Integer>> topActors;
    private String topActor = "";
    private int topActorCount;
    private List<Map.Entry<String, Integer>> topDirectors;
    private String topDirector = "";
    private int topDirectorCount;
    private String topOrigin = "";
    private int topOriginCount;
    private List<Map.Entry<String, Integer>> topOrigins;
    private String topLanguage = "";
    private List<Map.Entry<String, Integer>> topLanguages;
}
