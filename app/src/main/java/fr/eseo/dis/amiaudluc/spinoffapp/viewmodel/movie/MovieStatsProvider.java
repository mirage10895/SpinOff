package fr.eseo.dis.amiaudluc.spinoffapp.viewmodel.movie;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import fr.eseo.dis.amiaudluc.spinoffapp.database.dao.model.MovieDatabase;
import lombok.Getter;

/**
 * Turns the movie database source into a {@link MovieStats} LiveData.
 * <p>
 * The aggregation is delegated to {@link MovieStatsCalculator} and runs off the main thread,
 * mirroring {@code SerieStatsProvider}. If the database is invalidated while a computation is
 * running, a single extra pass is scheduled with the freshest data.
 */
public class MovieStatsProvider {

    @Getter
    private final LiveData<MovieStats> stats;

    private volatile List<MovieDatabase> movies;

    private final MediatorLiveData<MovieStats> statsLiveData = new MediatorLiveData<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final AtomicBoolean recomputeRequested = new AtomicBoolean(false);

    public MovieStatsProvider(LiveData<List<MovieDatabase>> moviesSource) {
        statsLiveData.addSource(moviesSource, list -> {
            this.movies = list;
            scheduleRecompute();
        });
        this.stats = statsLiveData;
    }

    private void scheduleRecompute() {
        if (recomputeRequested.getAndSet(true)) {
            return;
        }
        executor.execute(this::runRecompute);
    }

    private void runRecompute() {
        do {
            recomputeRequested.set(false);
            statsLiveData.postValue(MovieStatsCalculator.calculate(movies));
        } while (recomputeRequested.get());
    }

    /** Releases the background executor. Call it when the owning ViewModel is cleared. */
    public void clear() {
        executor.shutdownNow();
    }
}
