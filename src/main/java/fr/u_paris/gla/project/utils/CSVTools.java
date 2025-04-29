package fr.u_paris.gla.project.utils;

import java.io.BufferedReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;
import java.util.stream.Stream;

import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.CSVWriterBuilder;
import com.opencsv.ICSVParser;
import com.opencsv.ICSVWriter;
import com.opencsv.exceptions.CsvValidationException;

/**
 * Classe utilitaire pour la manipulation des fichiers CSV.
 * Fournit des méthodes pour lire et écrire des fichiers CSV.
 * Utilise par défaut l'encodage UTF-8 et le séparateur défini par {@link #SEPARATOR}.
 */
public final class CSVTools {

    /** Séparateur utilisé pour les fichiers CSV */
    private static final char SEPARATOR = ';';

    /** Constructeur privé pour classe utilitaire */
    private CSVTools() {
        // Classe utilitaire
    }

    /**
     * Lit un fichier CSV depuis une URL et traite chaque ligne avec un consommateur.
     * Le fichier doit être encodé en UTF-8 et utiliser le séparateur défini par {@link #SEPARATOR}.
     * La première ligne (en-tête) est ignorée.
     *
     * @param url L'URL du fichier CSV à lire
     * @param contentLineConsumer Le consommateur qui traite chaque ligne du CSV
     * @throws IOException En cas d'erreur lors de la lecture du fichier ou si le format CSV est invalide
     */
    public static void readCSVFromURL(String url, Consumer<String[]> contentLineConsumer)
            throws IOException {
        ICSVParser parser = new CSVParserBuilder().withSeparator(SEPARATOR).build();
        try (InputStream is = new URL(url).openStream();
                Reader reader = new BufferedReader(
                        new InputStreamReader(is, StandardCharsets.UTF_8))) {
            CSVReaderBuilder csvBuilder = new CSVReaderBuilder(reader)
                    .withCSVParser(parser);
            try (CSVReader csv = csvBuilder.build()) {
                String[] line = csv.readNextSilently(); // Eliminate header
                while (csv.peek() != null) {
                    line = csv.readNext();
                    contentLineConsumer.accept(line);
                }
            }
        } catch (CsvValidationException e) {
            throw new IOException("Invalid csv file", e); //$NON-NLS-1$
        }
    }


    /**
     * Écrit un flux de données dans un fichier CSV.
     * Utilise l'encodage UTF-8 et le séparateur défini par {@link #SEPARATOR}.
     *
     * @param filename Le nom du fichier de sortie
     * @param contentLineConsumer Le flux de données à écrire (chaque élément est un tableau de chaînes)
     * @throws IOException En cas d'erreur lors de l'écriture du fichier
     */
    public static void writeCSVToFile(String filename,
            Stream<String[]> contentLineConsumer) throws IOException {
        try (FileWriter writer = new FileWriter(filename, StandardCharsets.UTF_8)) {
            CSVWriterBuilder wBuilder = new CSVWriterBuilder(writer).withSeparator(SEPARATOR);
            try (ICSVWriter csv = wBuilder.build()) {
                contentLineConsumer.forEachOrdered(csv::writeNext);
            }
        }
    }

}
