package fr.u_paris.gla.project.idfm;

import java.io.*;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class IDFMScheduleExtractor {

    private static final String IDFM_GTFS_URI ="https://data.iledefrance-mobilites.fr/api/explore/v2.1/catalog/datasets/offre-horaires-tc-gtfs-idfm/files/a925e164271e4bca93433756d6a340d1?apikey=244c5792ae7043485f7a32deb5d417e805c5c13d5e14326c4635270e";
    private static final String STOP_TIMES_FILE = "stop_times.txt";


    public static void main(String[] args) {
        try {
            // Step 1: Download the ZIP file
            byte[] zipBytes = downloadZipFile(IDFM_GTFS_URI);

            // Step 2: Extract the ZIP file and print the content of the specific file
            extractAndPrintFile(zipBytes, STOP_TIMES_FILE);

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Download the ZIP file from the URI
    private static byte[] downloadZipFile(String uri) throws IOException, InterruptedException, URISyntaxException {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(uri))
                .GET()
                .build();

        HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() != 200) {
            throw new IOException("Failed to download file: HTTP " + response.statusCode());
        }

        return response.body();
    }

    // Extract the ZIP file and print the content of the specific file
    private static void extractAndPrintFile(byte[] zipBytes, String fileName) throws IOException {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(zipBytes);
             ZipInputStream zis = new ZipInputStream(bis)) {

            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                String entryName = entry.getName();

                // Check if the entry matches the specified file name
                if (entryName.equals(fileName)) {
                    System.out.println("Found file: " + entryName);

                    // Print the file content line by line
                    printFileContent(zis);
                    return; // Exit after finding and printing the file
                }
            }

            System.err.println("File not found in ZIP: " + fileName);
        }
    }

    // Print the file content line by line
    private static void printFileContent(ZipInputStream zis) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(zis))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        }
    }
}
