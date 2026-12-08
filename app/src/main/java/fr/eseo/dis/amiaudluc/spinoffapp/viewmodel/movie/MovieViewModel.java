package fr.eseo.dis.amiaudluc.spinoffapp.viewmodel.movie;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.Transformations;

import java.util.List;

import fr.eseo.dis.amiaudluc.spinoffapp.api.tmdb.TmdbApiRepository;
import fr.eseo.dis.amiaudluc.spinoffapp.api.tmdb.beans.Movie;
import fr.eseo.dis.amiaudluc.spinoffapp.database.dao.model.MovieDatabase;
import fr.eseo.dis.amiaudluc.spinoffapp.repositories.MovieRepository;
import fr.eseo.dis.amiaudluc.spinoffapp.ui.common.adapter.WatchProviderAdapterData;
import lombok.Getter;

public class MovieViewModel extends AndroidViewModel {

    private static final String MOVIE_ID_KEY = "movieId";
    private final SavedStateHandle savedStateHandle;

    @Getter
    private final LiveData<Movie> movie;
    @Getter
    private final LiveData<List<WatchProviderAdapterData>> movieWatchProviders;
    @Getter
    private final LiveData<List<MovieDatabase>> databaseMovies;
    @Getter
    private final LiveData<MovieStats> movieStats;

    private final MovieRepository movieRepository;
    private final MovieStatsProvider statsProvider;

    public MovieViewModel(@NonNull Application application, @NonNull SavedStateHandle savedStateHandle) {
        super(application);
        this.savedStateHandle = savedStateHandle;
        LiveData<Integer> movieIdTrigger = savedStateHandle.getLiveData(MOVIE_ID_KEY);

        TmdbApiRepository apiRepository = TmdbApiRepository.getInstance();
        this.movieRepository = MovieRepository.getRepository(application);

        this.movie = Transformations.switchMap(movieIdTrigger, apiRepository::getMovieById);
        this.movieWatchProviders = Transformations.switchMap(
                movie,
                fetched -> apiRepository.fetchMovieWatchProvider(fetched.getId(), fetched.getImdbId())
        );

        this.databaseMovies = movieRepository.fetchAll();
        // Statistics are delegated to a dedicated provider, like the series ones: it owns the
        // aggregation LiveData, the background computation and the coalescing of invalidations.
        this.statsProvider = new MovieStatsProvider(databaseMovies);
        this.movieStats = statsProvider.getStats();
    }

    @Override
    protected void onCleared() {
        statsProvider.clear();
    }

    // single page

    public void initGetMovieById(Integer id) {
        if (!id.equals(savedStateHandle.get(MOVIE_ID_KEY))) {
            savedStateHandle.set(MOVIE_ID_KEY, id);
        }
    }

    // database action

    public void insert(int movieId) {
        this.movieRepository.insert(movieId);
    }

    public void deleteMovieById(int id) {
        this.movieRepository.deleteMovieById(id);
    }

    public void setMovieWatched(int id, boolean watched) {
        this.movieRepository.setMovieWatched(id, watched);
    }
}
