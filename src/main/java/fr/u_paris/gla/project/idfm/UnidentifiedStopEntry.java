package fr.u_paris.gla.project.idfm;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import fr.u_paris.gla.project.utils.GPS;

/**
 * Représente un arrêt de transport dont le nom n'est pas encore identifié.
 * Cette classe étend StopEntry et maintient une liste de candidats potentiels
 * pour l'identification réelle de l'arrêt. Elle permet de :
 * <ul>
 *   <li>Gérer une liste de candidats possibles</li>
 *   <li>Résoudre l'identité réelle de l'arrêt</li>
 *   <li>Comparer les candidats selon leur distance</li>
 * </ul>
 */
public final class UnidentifiedStopEntry extends StopEntry {
    /** Liste des arrêts candidats pour cet emplacement */
    private List<StopEntry> candidates = new ArrayList<>();

    /**
     * Crée un nouvel arrêt non identifié.
     * 
     * @param longitude La longitude
     * @param latitude La latitude
     */
    public UnidentifiedStopEntry(double longitude, double latitude) {
        super("Unidentified", longitude, latitude); //$NON-NLS-1$
    }

    /**
     * Retourne une représentation textuelle de l'arrêt non identifié.
     * Inclut la liste des candidats potentiels.
     *
     * @return La chaîne formatée représentant l'arrêt
     */
    @Override
    public String toString() {
        return MessageFormat.format("UnidentifiedStop [candidates={0}]", this.candidates); //$NON-NLS-1$
    }

    /**
     * Détermine le candidat le plus probable pour cet arrêt.
     * Le choix se fait selon les règles suivantes :
     * <ul>
     *   <li>Si aucun candidat : retourne null</li>
     *   <li>Si un seul candidat : retourne ce candidat</li>
     *   <li>Si plusieurs candidats : retourne le plus proche géographiquement</li>
     * </ul>
     *
     * @return le candidat le plus probable, ou null si aucun candidat
     */
    public StopEntry resolve() {
        if (candidates.isEmpty()) {
            return null;
        }
        if (candidates.size() == 1) {
            return candidates.get(0);
        }
        Collections.sort(candidates, (Comparator<? super StopEntry>) (StopEntry s1,
                StopEntry s2) -> (int) Math.signum((GPS.distance(latitude, longitude,
                        s1.latitude, s1.longitude)
                        - GPS.distance(latitude, longitude, s2.latitude, s2.longitude))));

        return candidates.get(0);
    }

    /**
     * Ajoute un nouvel arrêt candidat à la liste des possibilités.
     * 
     * @param entry l'arrêt candidat à ajouter
     */
    public void addCandidate(StopEntry entry) {
        candidates.add(entry);
    }

    /**
     * Compare cet arrêt non identifié avec un autre objet.
     * Deux arrêts non identifiés sont égaux s'ils ont les mêmes coordonnées
     * et les mêmes candidats.
     *
     * @param obj l'objet à comparer
     * @return true si les objets sont égaux, false sinon
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (!super.equals(obj))
            return false;
        if (getClass() != obj.getClass())
            return false;
        UnidentifiedStopEntry other = (UnidentifiedStopEntry) obj;
        return Objects.equals(candidates, other.candidates);
    }

}
