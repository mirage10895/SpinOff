package fr.eseo.dis.amiaudluc.spinoffapp.ui.artists;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.squareup.picasso.Picasso;

import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import fr.eseo.dis.amiaudluc.R;
import fr.eseo.dis.amiaudluc.databinding.FragmentArtistBinding;
import fr.eseo.dis.amiaudluc.spinoffapp.api.tmdb.beans.Artist;
import fr.eseo.dis.amiaudluc.spinoffapp.api.tmdb.beans.Credits;
import fr.eseo.dis.amiaudluc.spinoffapp.api.tmdb.beans.Movie;
import fr.eseo.dis.amiaudluc.spinoffapp.api.tmdb.beans.Serie;
import fr.eseo.dis.amiaudluc.spinoffapp.ui.common.FragmentType;
import fr.eseo.dis.amiaudluc.spinoffapp.ui.common.ItemInterface;
import fr.eseo.dis.amiaudluc.spinoffapp.ui.common.MediaAdapter;
import fr.eseo.dis.amiaudluc.spinoffapp.ui.movies.MovieActivity;
import fr.eseo.dis.amiaudluc.spinoffapp.ui.series.SerieActivity;
import fr.eseo.dis.amiaudluc.spinoffapp.utils.DateUtils;
import fr.eseo.dis.amiaudluc.spinoffapp.viewmodel.ArtistViewModel;

/**
 * A simple {@link Fragment} subclass.
 */
public class ArtistFragment extends Fragment implements ItemInterface {

    private static final String ARG_ARTIST_ID = "artist_id";

    private FragmentArtistBinding binding;
    private ArtistViewModel artistViewModel;

    private ArtistFragment() {
        // Required empty public constructor
    }

    public static ArtistFragment newInstance(int artistId) {
        ArtistFragment fragment = new ArtistFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_ARTIST_ID, artistId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentArtistBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        artistViewModel = new ViewModelProvider(requireActivity()).get(ArtistViewModel.class);
        
        setupRecyclerViews();
        observeViewModel();
    }

    private void setupRecyclerViews() {
        binding.mediaMain.recyclerMovies.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.mediaMain.recyclerMovies.setHasFixedSize(true);

        binding.mediaMain.recyclerSeries.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.mediaMain.recyclerSeries.setHasFixedSize(true);
        
        binding.mediaMain.artistsLayer.setVisibility(View.GONE);
    }

    private void observeViewModel() {
        artistViewModel.getArtist().observe(getViewLifecycleOwner(), this::updateUI);
    }

    private void updateUI(Artist artist) {
        if (artist == null || binding == null) return;

        String link = getString(R.string.base_url_poster_500) + artist.getProfilePath();
        Picasso.get()
                .load(link)
                .fit()
                .centerCrop()
                .error(R.drawable.ic_unknown)
                .into(binding.posterIc);

        List<Movie> movies = resolvableCast(artist.getMovies(), Movie::getPopularity);
        if (movies.isEmpty()) {
            binding.mediaMain.moviesLayer.setVisibility(View.GONE);
        } else {
            binding.mediaMain.moviesLayer.setVisibility(View.VISIBLE);
            binding.mediaMain.recyclerMovies.setAdapter(new MediaAdapter(
                    requireContext(),
                    this,
                    movies.stream()
                            .sorted(Comparator.comparing(Movie::getPopularity).reversed())
                            .map(Movie::toAdapterFormat)
                            .collect(Collectors.toList()),
                    true
            ));
        }

        List<Serie> series = resolvableCast(artist.getSeries(), Serie::getPopularity);
        if (series.isEmpty()) {
            binding.mediaMain.seriesLayer.setVisibility(View.GONE);
        } else {
            binding.mediaMain.seriesLayer.setVisibility(View.VISIBLE);
            binding.mediaMain.recyclerSeries.setAdapter(new MediaAdapter(
                    requireContext(),
                    this,
                    series.stream()
                            .sorted(Comparator.comparing(Serie::getPopularity).reversed())
                            .map(Serie::toAdapterFormat)
                            .collect(Collectors.toList()),
                    true
            ));
        }

        binding.whoAreYou.setText(artist.getBiography() != null ? artist.getBiography() : getString(R.string.emptyField));

        if (artist.getBirthday() != null) {
            String birthDate = DateUtils.toDisplayString(artist.getBirthday());
            String birthPlace = artist.getPlaceOfBirth() != null ? artist.getPlaceOfBirth() : "";
            String stringBuilder = birthDate + (birthPlace.isEmpty() ? "" : " (" + birthPlace + ")");
            binding.birthday.setText(stringBuilder);
        } else {
            binding.birthday.setText(R.string.emptyField);
        }

        binding.seeMore.setText(artist.getHomepage() != null ? artist.getHomepage() : getString(R.string.emptyField));
    }

    /**
     * Returns the cast of a TMDB credits payload, minus the ghost entries TMDB keeps for deleted
     * movies. Such an entry survives in the person credit index but loses every movie-level field
     * (popularity, vote average, release date) and its detail endpoint answers 404, so it can
     * neither be sorted nor opened. Popularity is used as the liveness marker: it is always set
     * for a title that still exists.
     */
    private static <T> List<T> resolvableCast(Credits<T> credits, Function<T, Double> popularity) {
        if (credits == null || credits.getCast() == null) {
            return List.of();
        }
        return credits.getCast().stream()
                .filter(media -> popularity.apply(media) != null)
                .collect(Collectors.toList());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onItemClick(Integer id, FragmentType type) {
        if (type == null) return;
        
        if (type == FragmentType.MOVIE) {
            Intent intent = new Intent(requireContext(), MovieActivity.class);
            intent.putExtra("id", id);
            startActivity(intent);
        } else if (type == FragmentType.SERIE) {
            Intent intent = new Intent(requireContext(), SerieActivity.class);
            intent.putExtra("id", id);
            startActivity(intent);
        }
    }

    @Override
    public void onRegisterContextMenu(View view, Integer id) {
        // unused
    }
}
