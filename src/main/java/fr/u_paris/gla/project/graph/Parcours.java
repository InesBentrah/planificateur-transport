package fr.u_paris.gla.project.graph;

import fr.u_paris.gla.project.idfm.IDFMNetworkDataService;
import fr.u_paris.gla.project.idfm.UpcomingScheduledTimeStop;
import fr.u_paris.gla.project.io.ScheduleFormat;
import org.neo4j.graphdb.*;

import fr.u_paris.gla.project.utils.GPS;

import java.util.*;

/**
 * Classe abstraite représentant un parcours dans le réseau de transport.
 */
public abstract class Parcours {

    /** Couleur utilisée pour la marche à pied. */
    private final String walking_color = "C1D95C";

    /** Libellé pour la marche à pied. */
    private final String walking = "Marche à pied";

    /** Temps de changement entre deux lignes. */
    private final int temps_de_changement = 2;

    /** Temps entre deux stations. */
    private final int time_between_station = 1;

    /** Base de données Neo4j embarquée. */
    protected final EmbeddedNeo4j embeddedNeo4j;

    /** Service de données IDFM. */
    private IDFMNetworkDataService provider;

    /** Services utilitaires pour les arrêts. */
    protected final StopServices stopServices;

    /** Map des distances minimales pour chaque arrêt. */
    protected Map<Coordonnees, Double> distances = new HashMap<>();

    /** Map des durées de trajet pour chaque arrêt. */
    protected Map<Coordonnees, Integer> duree = new HashMap<>();

    /** Map des horaires pour chaque arrêt. */
    protected Map<Coordonnees, String> timeMap = new HashMap<>();

    /** Map du précédent dans le chemin calculé. */
    protected Map<Coordonnees, Coordonnees> previous = new HashMap<>();

    /** Map de l'heure courante à chaque arrêt. */
    protected Map<Coordonnees, String> cur_time = new HashMap<>();

    /** Map des lignes empruntées dans le chemin. */
    protected Map<Coordonnees, String> lineMap = new HashMap<>();

    /** Map des couleurs des lignes. */
    protected Map<Coordonnees, String> lineColorMap = new HashMap<>();

    /** File de priorité pour le parcours. */
    protected PriorityQueue<Coordonnees> queue;

    /** Map de tous les arrêts du graphe. */
    protected Map<Coordonnees, Stop> stopMap = new HashMap<>();

    private Coordonnees start;
    private  Coordonnees end;

    private Coordonnees startStop;
    private  Coordonnees endStop;

    private String startTime;

    /**
     * Constructeur de Parcours.
     * @param embeddedNeo4j Base de données Neo4j
     * @param stopservices Services des arrêts
     */
    public Parcours(EmbeddedNeo4j embeddedNeo4j, StopServices stopservices) {
        this.embeddedNeo4j = embeddedNeo4j;
        this.stopServices = stopservices;
        provider = embeddedNeo4j.getAppDataManager().getIdfmNetworkDataService();
        start = null;
        end = null;
        startStop = null;
        endStop = null;

        try (Transaction tx = this.embeddedNeo4j.getGraphDb().beginTx()) {
            ResourceIterator<Node> stops = tx.findNodes(Label.label("Stop"));
            while (stops.hasNext()) {
                Node stop = stops.next();
                Coordonnees c = new Coordonnees((double) stop.getProperty("lat"), (double) stop.getProperty("lon"));
                Stop s = new Stop((String) stop.getProperty("name"), c);
                this.distances.put(c, Double.MAX_VALUE);
                this.duree.put(c, Integer.MAX_VALUE);
                this.stopMap.put(c, s);
            }
        }
    }

    /**
     * Convertit une heure au format HH:mm en minutes.
     * @param time Heure au format HH:mm
     * @return Minutes
     */
    public static int parseTime(String time) {
        String[] parts = time.split(":");
        int minutes = Integer.parseInt(parts[0]);
        int seconds = Integer.parseInt(parts[1]);
        if (seconds > 0) minutes += 1;
        return minutes;
    }

    /**
     * Retourne le comparateur utilisé pour le parcours.
     * @param endStop Arrêt d'arrivée
     * @param distance Si vrai, compare par distance
     * @return Comparateur
     */
    public abstract Comparator<Coordonnees> getComparator(Coordonnees endStop, boolean distance);

    /**
     * Lance le calcul du plus court chemin.
     * @param start Coordonnées de départ
     * @param end Coordonnées d'arrivée
     * @param distance Si vrai, optimise la distance
     * @param time Heure de départ
     * @param stationsAEviter Liste des stations à éviter
     * @param lignesAEviter Liste des lignes à éviter
     */
    public void plusCourtChemin(Coordonnees start, Coordonnees end, boolean distance, String time, ArrayList<String> stationsAEviter, ArrayList<String> lignesAEviter){
         this.startStop = start;
         this.endStop = end;
         this.startTime = time;
        if(stopMap.get(start) == null){
            this.startStop =  stopServices.findClosestNode(start.getLatitude(), start.getLongitude());
            this.start = start;
            double distancebetweenboth = GPS.distance(start.getLatitude(), start.getLongitude(), startStop.getLatitude(), startStop.getLongitude());
            int distanceintime = GPS.distanceInMinute(distancebetweenboth);
            int distanceAtTheStopInMinute = ScheduleFormat.convertToMinutes(startTime) + distanceintime;
            time = ScheduleFormat.convertToTimeFormat(distanceAtTheStopInMinute); //calcul du temps pour arriver à l'arrêt
        }
        if(stopMap.get(end) == null){
            this.endStop =  stopServices.findClosestNode(end.getLatitude(), end.getLongitude());
            this.end = end;
        }
        plusCourtCheminAlgo(this.startStop,this.endStop, distance,time, stationsAEviter, lignesAEviter);
    }

    /**
     * Calcul du plus court chemin entre deux arrêts.
     * @param start Coordonnées de départ
     * @param end Coordonnées d'arrivée
     * @param distance Si vrai, optimise la distance
     * @param time Heure de départ
     * @param stationsAEviter Liste des stations à éviter
     * @param lignesAEviter Liste des lignes à éviter
     */
    private void plusCourtCheminAlgo(Coordonnees startStop, Coordonnees endStop, boolean distance, String time, ArrayList<String> stationsAEviter, ArrayList<String> lignesAEviter) {
        duree.put(startStop, 0);
        distances.put(startStop, 0.0);
        queue = new PriorityQueue<>(getComparator(endStop, distance));
        queue.add(startStop);

        String currentTime;
        int currentTimeInMinute;
        boolean firstNeighborDone = false;
        try (Transaction tx = this.embeddedNeo4j.getGraphDb().beginTx()) {
            while (!queue.isEmpty()) {
                Coordonnees current = queue.poll();
                currentTime = cur_time.getOrDefault(current, time);

                if (current.equals(endStop)) break;

                String requete = "MATCH (s:Stop) WHERE s.lat = $lat AND s.lon = $lon RETURN s";
                Map<String, Object> params = new HashMap<>();
                params.put("lat", current.getLatitude());
                params.put("lon", current.getLongitude());

                Result result = tx.execute(requete, params);
                Node currentNode = result.hasNext() ? (Node) result.next().get("s") : null;

                if (currentNode == null) {
                    System.out.println("Noeud non trouvé : " + current);
                    return;
                }

                for (Relationship rel : currentNode.getRelationships()) {//recup tt les relations
                    String lineid="";
                    String type="";
                    Node neighborNode = rel.getOtherNode(currentNode);
                    Coordonnees neighbor = new Coordonnees((double) neighborNode.getProperty("lat"), (double) neighborNode.getProperty("lon"));
                    String name = (String) neighborNode.getProperty("name");
                    if(stationsAEviter.contains(name)) continue;

                    double weight = (double) rel.getProperty("distance");
                    double newDist = distances.get(current) + weight;

                    String line = (rel.isType(EmbeddedNeo4j.RelTypes.NEXT) ) ? (String) rel.getProperty("line") : walking;

                    if(lignesAEviter.contains(line)) continue;
                    
                    lineid = (rel.isType(EmbeddedNeo4j.RelTypes.NEXT) ) ? (String) rel.getProperty("lineid") : null;
                    type = (rel.isType(EmbeddedNeo4j.RelTypes.NEXT) ) ? (String) rel.getProperty("linetype") : null;

                    int changement = (lineMap.get(current) != null && lineMap.get(current).compareTo(line) == 0)?0:temps_de_changement; //si on fait un changement -> 2min pour faire un changement
                    int timeUntilNext = changement;//line map peut aussi etre null si ca commence par autre chose
                    currentTimeInMinute = ScheduleFormat.convertToMinutes(currentTime);

                        //calcul du temps pour le prochain transport si changement
                    if(changement > 0 && lineid != null && type != null){
                        //recuperation des horaires
                        List<String> nextSchedule = UpcomingScheduledTimeStop.calculateUpcomingScheduledTimeStop(provider,lineid,(String)currentNode.getProperty("name"),(String)neighborNode.getProperty("name"),currentTime);
                        List<Integer> nextScheduleInMinute = new ArrayList<>();

                        //recuperation de l'horaire le plus proche atteignable (donc > temps actuel + temps de changement)
                        for(String schedule : nextSchedule){
                            nextScheduleInMinute.add(ScheduleFormat.convertToMinutes(schedule));
                        }

                        Collections.sort(nextScheduleInMinute);
                        timeUntilNext = getTimeUntilNext(nextScheduleInMinute,currentTimeInMinute,type);
                    }

                    int nextChangementTime = currentTimeInMinute + timeUntilNext;

                    int newTime = timeUntilNext + duree.get(current)
                    + (rel.isType(EmbeddedNeo4j.RelTypes.NEXT) ?
                        parseTime((String) rel.getProperty("time"))  + time_between_station// si next
                        : GPS.distanceInMinute(weight)); // si walk

                    int newcurrenttime = currentTimeInMinute + timeUntilNext + (rel.isType(EmbeddedNeo4j.RelTypes.NEXT) ?
                            parseTime((String) rel.getProperty("time")) + time_between_station // si next
                            : GPS.distanceInMinute(weight)); // si walk



                    boolean better = (distance) ?
                        newDist < distances.getOrDefault(neighbor, Double.MAX_VALUE)
                        : newTime < duree.getOrDefault(neighbor, Integer.MAX_VALUE);
                    if(!better) continue;


                    duree.put(neighbor, newTime);
                    distances.put(neighbor, newDist);
                    previous.put(neighbor, current);
                    //rajouter l'horaire et la coordonnée
                    timeMap.put(current,ScheduleFormat.convertToTimeFormat(nextChangementTime));
                    cur_time.put(neighbor,ScheduleFormat.convertToTimeFormat(newcurrenttime));

                    
                    if (!firstNeighborDone && current.equals(startStop)) {
                        line = (rel.isType(EmbeddedNeo4j.RelTypes.NEXT))? (String) rel.getProperty("line") : walking;
                        String color = (rel.isType(EmbeddedNeo4j.RelTypes.NEXT))? (String) rel.getProperty("color") : walking_color;
                    
                        lineMap.put(neighbor, line);
                        lineColorMap.put(neighbor, color);
                    
                        firstNeighborDone = true;
                    }  

                    if(rel.isType(EmbeddedNeo4j.RelTypes.NEXT)) { //si next
                        String color = (String) rel.getProperty("color");
                        lineMap.put(neighbor, line);
                        lineColorMap.put(neighbor, color);
                    } else{
                        lineMap.put(neighbor, line);
                        lineColorMap.put(neighbor, walking_color);
                    }
                    queue.add(neighbor);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private int getTimeUntilNext(List<Integer> scheduleInMinute, int currentTimeInMinute, String type){

        for (Integer time : scheduleInMinute) {
            if (time > currentTimeInMinute + temps_de_changement) {
                return time - (currentTimeInMinute + temps_de_changement);
            }
        }

        int ret = temps_de_changement;
        switch (type){
            case "Subway": ret = 3; break;
            case "Bus": ret = 10; break;
            case "Tram": ret = 7; break;
            case "Rail": ret = 7; break;
        }

       return ret;
    }

    /**
     * Retourne le trajet calculé.
     * @return Trajet
     */
    public Trajet getTrajet() {
        Trajet res = new Trajet();
        Coordonnees tmp = this.endStop;

        if(this.end != null){//cas ou coordonnée ne correspond pas à un arrêt
            double distance = GPS.distance(this.end.getLatitude(),this.end.getLongitude(),this.endStop.getLatitude(),this.endStop.getLongitude());
            int distanceinminute = GPS.distanceInMinute(distance);
            int arrivaltime = ScheduleFormat.convertToMinutes(cur_time.get(this.endStop)) + distanceinminute;
            res.addTransport(new Stop("arrivee",null),walking,distance,distanceinminute,walking_color,null,ScheduleFormat.convertToTimeFormat(arrivaltime));//il faudrait que ce soit l'adresse ici ou la coordonnée //pour l'heure c'est celle du dernier + temps de marcher
            System.out.println("arret : "+ null + " line: "+ walking+ " nextschedule: "+ null+ " cur_time: "+ ScheduleFormat.convertToTimeFormat(arrivaltime));
        }

        while (previous.containsKey(tmp)) {
            Stop stop = stopMap.get(tmp);
            Coordonnees prevStop = previous.get(tmp);
            String line = lineMap.get(tmp);
            String color = lineColorMap.get(tmp);
            String time = timeMap.get(tmp);


            if (stop != null){
                res.addTransport(stop, line, distances.get(tmp) - distances.get(prevStop), duree.get(tmp) - duree.get(prevStop), color,time,cur_time.get(tmp));
                System.out.println("arret : "+ stop.getNomArret() + " coordinates: "+ stop.getCoordonnees().getLatitude() + "," + stop.getCoordonnees().getLongitude()+  " line: "+ line+ " nextschedule: "+ time+ " cur_time: "+ cur_time.get(tmp));
            }
            tmp = prevStop;
        }

        Stop startst = stopMap.get(this.startStop);
        if (startst != null) {

            if(this.start != null){//cas ou coordonnée ne correspond pas à un arrêt
                double distance = GPS.distance(this.start.getLatitude(),this.start.getLongitude(),this.startStop.getLatitude(),this.startStop.getLongitude());
                int distanceInMinute = GPS.distanceInMinute(distance);
                int timeInMinute = ScheduleFormat.convertToMinutes(startTime) +distanceInMinute ;//current + temps de marcher jusqu'à l'arrêt
                String time = ScheduleFormat.convertToTimeFormat(timeInMinute);
                res.addTransport(startst, walking, distance,distanceInMinute, walking_color, timeMap.get(this.startStop),time);// current_time + walk
                res.addTransport(new Stop("depart",null),null,0,0,null,startTime,startTime);//il faudrait que ce soit l'adresse ici ou la coordonnée
                System.out.println("arret : "+ startst.getNomArret() + " coordinates: "+ startst.getCoordonnees().getLatitude() + "," + startst.getCoordonnees().getLongitude()+ " line: "+ walking+ " nextscheduletime: "+  timeMap.get(this.startStop) + " cur_time: "+ time);
                System.out.println("arret : "+ null + " line: "+ null+ " nextscheduletime: "+  startTime + " cur_time: "+ startTime);
                //premier premier arrêt donc current = current
            }
            else {
                res.addTransport(startst, lineMap.get(this.startStop), 0, 0, lineColorMap.get(this.startStop), timeMap.get(this.startStop),startTime);//current time
                System.out.println("arret : "+ startst.getNomArret() + " line: "+ lineMap.get(this.startStop)+ " nextscheduletime: "+  timeMap.get(this.startStop) + " cur_time: "+ startTime);
            }


        }

        clearMaps();

        res.correctsRoute();
        return res;
    }

    /**
     * Réinitialise les maps internes.
     */
    public void clearMaps() {
        this.end = null;
        this.start = null;
        this.startStop = null;
        this.endStop = null;
        this.startTime = "";
        previous.clear();
        lineMap.clear();
        lineColorMap.clear();
        timeMap.clear();
        cur_time.clear();
        if (queue != null) queue.clear();
        for (Coordonnees c : distances.keySet()) {
            distances.put(c, Double.MAX_VALUE);
            duree.put(c, Integer.MAX_VALUE);
        }
    }
}