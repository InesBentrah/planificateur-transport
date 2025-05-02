package fr.u_paris.gla.project.idfm;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Représente une ligne de transport en commun.
 * Cette classe contient le nom de la ligne et l'ensemble des chemins possibles.
 */
public final class TraceEntry {
    /** Nom de la ligne de transport */
    public final String lname;
    public final String id ;
    /** Couleur de la ligne */
    public String color;

    /** Liste des chemins possibles */
    private final List<Path> paths = new ArrayList<>();
    private final String type;

    /**
     * Crée une nouvelle ligne de transport.
     * 
     * @param lname Le nom de la ligne
     */
    public TraceEntry(String lname, String type, String id) {
        this.lname = lname;
        this.type = type;
        this.id = id;
    }

    public String getType() {
        return type;
    }


    /**
     * Retourne la liste des chemins.
     *
     * @return Une vue non modifiable des chemins
     */
    public List<Path> getPaths() {
        return Collections.unmodifiableList(paths);
    }

    /**
     * Ajoute un nouveau chemin à la ligne.
     *
     * @param path La liste des arrêts constituant le chemin
     */
    public void addPath(Path path) {
        paths.add(path);
    }

    /**
     * Ajoute la couleur de la ligne.
     *
     * @param color La couleur de la ligne en hexadécimal
     */
    public void setColor(String color) {
        this.color = color;
    }
}
