package fr.u_paris.gla.project.idfm;

import java.io.IOException;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import fr.u_paris.gla.project.utils.CSVTools;
import fr.u_paris.gla.project.utils.GPS;

/**
 * Extracteur de données du réseau de transport IDFM (Île-de-France Mobilités).
 * Cette classe permet de récupérer et transformer les données du réseau de transport
 * à partir des APIs d'IDFM. Elle gère :
 * <ul>
 *   <li>Le téléchargement des données des traces GPS des lignes</li>
 *   <li>Le téléchargement des données des arrêts</li>
 *   <li>La mise en correspondance des arrêts avec les traces GPS</li>
 *   <li>La génération d'un fichier CSV avec le réseau complet</li>
 * </ul>
 */
public class IDFMNetworkExtractor {

    /** Logger pour les informations sur le processus d'extraction */
    private static final Logger LOGGER = Logger.getLogger(IDFMNetworkExtractor.class.getName());

    /** URL de l'API IDFM pour les traces des lignes */
    private static final String TRACE_FILE_URL = "https://data.iledefrance-mobilites.fr/api/explore/v2.1/catalog/datasets/traces-des-lignes-de-transport-en-commun-idfm/exports/csv?lang=fr&timezone=Europe%2FBerlin&use_labels=true&delimiter=%3B";
    /** URL de l'API IDFM pour les arrêts */
    private static final String STOPS_FILE_URL = "https://data.iledefrance-mobilites.fr/api/explore/v2.1/catalog/datasets/arrets-lignes/exports/csv?lang=fr&timezone=Europe%2FBerlin&use_labels=true&delimiter=%3B";

    /** Index de l'identifiant dans le CSV des traces */
    private static final int IDFM_TRACE_ID_INDEX = 0;
    /** Index du nom court dans le CSV des traces */
    private static final int IDFM_TRACE_SNAME_INDEX = 1;
    /** Index de la forme dans le CSV des traces */
    private static final int IDFM_TRACE_SHAPE_INDEX = 6;

    /** Index de l'identifiant de route dans le CSV des arrêts */
    private static final int IDFM_STOPS_RID_INDEX = 0;
    /** Index du nom dans le CSV des arrêts */
    private static final int IDFM_STOPS_NAME_INDEX = 3;
    /** Index de la longitude dans le CSV des arrêts */
    private static final int IDFM_STOPS_LON_INDEX = 4;
    /** Index de la latitude dans le CSV des arrêts */
    private static final int IDFM_STOPS_LAT_INDEX = 5;

    /** Estimation du nombre moyen d'arrêts par ligne */
    private static final int GUESS_STOPS_BY_LINE = 5;
    /** Distance maximale en kilomètres pour associer un arrêt à une trace */
    private static final double QUARTER_KILOMETER = .25;

    /**
     * Point d'entrée principal pour l'extraction des données IDFM.
     * Cette méthode :
     * <ol>
     *   <li>Télécharge les traces des lignes</li>
     *   <li>Télécharge les arrêts</li>
     *   <li>Associe les arrêts aux traces</li>
     *   <li>Génère le fichier de sortie au format CSV</li>
     * </ol>
     * 
     * @param outputFile Le chemin du fichier de sortie où écrire les données
     */
    public static void extract(String outputFile, String terminusFile) {
        Map<String, TraceEntry> traces = new HashMap<>();
        try {
            CSVTools.readCSVFromURL(TRACE_FILE_URL,
                    (String[] line) -> addLine(line, traces));
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error while reading the line paths", e);
        }

        List<StopEntry> stops = new ArrayList<>(traces.size() * GUESS_STOPS_BY_LINE);
        try {
            CSVTools.readCSVFromURL(STOPS_FILE_URL,
                    (String[] line) -> addStop(line, traces, stops));
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error while reading the stops", e);
        }

        cleanTraces(traces);

        CSVStreamProvider provider = new CSVStreamProvider(traces.values().iterator());
        writeStartStopsToCSV(terminusFile, new ArrayList<>(traces.values()));


        try {
            CSVTools.writeCSVToFile(outputFile, Stream.iterate(provider.next(),
                    t -> provider.hasNext(), t -> provider.next()));
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, e, () -> MessageFormat.format("Could not write in file {0}", outputFile));
        }
    }

    /**
     * Nettoie les traces en retirant les lignes avec des arrêts non identifiés.
     * Une ligne est retirée si au moins un de ses arrêts n'a pas pu être associé
     * à un arrêt réel du réseau.
     *
     * @param traces La map des traces à nettoyer, indexée par identifiant
     */
    private static void cleanTraces(Map<String, TraceEntry> traces) {
        Set<String> toRemove = new HashSet<>();
        for (Entry<String, TraceEntry> traceEntry : traces.entrySet()) {
            TraceEntry trace = traceEntry.getValue();
            if (!cleanLine(trace.getPaths())) {
                LOGGER.severe(() -> MessageFormat.format(
                        "Missing stop for line {0}. Line will be removed", trace.lname));
                toRemove.add(traceEntry.getKey());
            }
        }

        for (String string : toRemove) {
            traces.remove(string);
        }
    }

    /**
     * Nettoie une ligne en résolvant ses arrêts non identifiés.
     * Pour chaque arrêt non identifié, tente de trouver l'arrêt réel correspondant.
     *
     * @param stops Liste des chemins possibles avec leurs arrêts
     * @return true si tous les arrêts ont pu être résolus, false sinon
     */
    private static boolean cleanLine(List<Path> stops) {
        for (Path path : stops) {
            for (int i = 0; i < path.size(); i++) {
                StopEntry stop = path.get(i);
                if (!(stop instanceof UnidentifiedStopEntry)) {
                    continue;
                }
                UnidentifiedStopEntry unidentified = (UnidentifiedStopEntry) stop;
                StopEntry stopResolution = unidentified.resolve();
                if (stopResolution == null) {
                    return false;
                }
                path.set(i, stopResolution);
            }
        }
        return true;
    }

    /**
     * Ajoute un arrêt aux traces existantes.
     * Si l'arrêt est proche d'un point non identifié d'une trace,
     * il est ajouté comme candidat pour ce point.
     *
     * @param line Les données de l'arrêt au format CSV
     * @param traces La map des traces existantes
     * @param stops La liste de tous les arrêts
     */
    private static void addStop(String[] line, Map<String, TraceEntry> traces,
            List<StopEntry> stops) {
        StopEntry entry = new StopEntry(line[IDFM_STOPS_NAME_INDEX],
                Double.parseDouble(line[IDFM_STOPS_LON_INDEX]),
                Double.parseDouble(line[IDFM_STOPS_LAT_INDEX]));
        String rid = line[IDFM_STOPS_RID_INDEX];
        traces.computeIfPresent(rid,
                (String k, TraceEntry trace) -> addCandidate(trace, entry));
        stops.add(entry);
    }

    /**
     * Ajoute une ligne de trace à la map des traces.
     * Les chemins fournis sont ajoutés à la trace.
     *
     * @param line Les données de la ligne au format CSV
     * @param traces La map des traces à mettre à jour
     */
    private static void addLine(String[] line, Map<String, TraceEntry> traces) {
        TraceEntry entry = new TraceEntry(line[IDFM_TRACE_SNAME_INDEX]);
        List<List<StopEntry>> buildPaths = buildPaths(line[IDFM_TRACE_SHAPE_INDEX]);
        
        /*
        * La boucle suivante corrige le problème de la ligne suivante : entry.getPaths().addAll(buildPaths)
        * Cela est nécessaire car getPaths() renvoie une liste non modifiable.
        */

        for (List<StopEntry> list : buildPaths) {
            entry.addPath(list);
        }

        if (buildPaths.isEmpty()) {
            LOGGER.severe(() -> MessageFormat.format(
                    "Line {0} has no provided itinerary and was ignored", entry.lname));
        } else {
            traces.put(line[IDFM_TRACE_ID_INDEX], entry);
        }
    }

    /**
     * Ajoute un arrêt candidat à une trace existante.
     * Si l'arrêt est à moins de {@link #QUARTER_KILOMETER} km d'un point non identifié,
     * il est ajouté comme candidat pour ce point.
     *
     * @param trace La trace à mettre à jour
     * @param entry L'arrêt candidat à ajouter
     * @return La trace mise à jour
     */
    private static TraceEntry addCandidate(TraceEntry trace, StopEntry entry) {
        for (Path path : trace.getPaths()) {
            for (StopEntry stopEntry : path) {
                if (stopEntry instanceof UnidentifiedStopEntry unidentified
                        && GPS.distance(entry.latitude, entry.longitude,
                                stopEntry.latitude,
                                stopEntry.longitude) < QUARTER_KILOMETER) {
                    unidentified.addCandidate(entry);
                }
            }
        }
        return trace;
    }

    /**
     * Construit les chemins possibles à partir d'une chaîne JSON.
     * Parse les coordonnées GPS et crée des arrêts non identifiés
     * pour chaque point du chemin.
     *
     * @param pathsJSON La chaîne JSON contenant les coordonnées des chemins
     * @return Une liste de chemins, chaque chemin étant une liste d'arrêts
     */
    private static List<List<StopEntry>> buildPaths(String pathsJSON) {
        List<List<StopEntry>> all = new ArrayList<>();
        try {
            JSONObject json = new JSONObject(pathsJSON);
            JSONArray paths = json.getJSONArray("coordinates");
            for (int i = 0; i < paths.length(); i++) {
                JSONArray path = paths.getJSONArray(i);
                List<StopEntry> stopsPath = new ArrayList<>();
                for (int j = 0; j < path.length(); j++) {
                    JSONArray coordinates = path.getJSONArray(j);

                    StopEntry entry = new UnidentifiedStopEntry(coordinates.getDouble(0),
                            coordinates.getDouble(1));

                    stopsPath.add(entry);
                }

                all.add(stopsPath);
            }
        } catch (JSONException e) {
            // Ignoring invalid element!
            LOGGER.log(Level.FINE, e,
                    () -> MessageFormat.format("Invalid json element {0}", pathsJSON)); //$NON-NLS-1$
        }
        return all;
    }


    public static List<StopEntry> extractStartStops(TraceEntry traceEntry) {
        List<StopEntry> startStops = new ArrayList<>();
        for (Path path : traceEntry.getPaths()) {
            startStops.add(path.getStart());
        }
        return startStops;
    }

    public static void writeStartStopsToCSV(String outputFile, List<TraceEntry> traceEntries) {
        // Prepare the data for CSV writing
        List<String[]> csvData = new ArrayList<>();

        // Add header (optional)
        csvData.add(new String[]{"Line Name", "Start Stop Name"});


        for (TraceEntry traceEntry : traceEntries) {
            List<StopEntry> startStops = extractStartStops(traceEntry);
            for (StopEntry startStop : startStops) {
                csvData.add(new String[]{
                        traceEntry.lname, // Line name
                        startStop.lname, // Start stop ID (assuming StopEntry has a getId() method)
                });
            }
        }

        // Write to CSV file
        try {
            CSVTools.writeCSVToFile(outputFile, csvData.stream());
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error writing start stops to CSV", e);
        }
    }
}