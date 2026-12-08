package fr.eseo.dis.amiaudluc.spinoffapp.viewmodel.stats;

/**
 * The "Tops" of a library: the most frequent genre combination, actor, director and production
 * country, each with the number of titles it comes from.
 * <p>
 * Shared by the movie and series statistics so the library screen binds both media types the
 * same way.
 */
public interface LibraryTops {

    String getTopCombination();

    int getTopCombinationCount();

    String getTopActor();

    int getTopActorCount();

    String getTopDirector();

    int getTopDirectorCount();

    String getTopOrigin();

    int getTopOriginCount();
}
