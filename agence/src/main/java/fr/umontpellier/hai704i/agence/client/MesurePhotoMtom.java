package fr.umontpellier.hai704i.agence.client;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

public class MesurePhotoMtom {

    public static void main(String[] args) throws Exception {
        String agence = args.length > 0 ? args[0] : "AGENCE_SOLEIL";
        String chambre = args.length > 1 ? args[1] : "101";
        String urlCible = args.length > 2 ? args[2] : "http://localhost:8091/hotel";
        Path dossierCaptures = Paths.get(args.length > 3 ? args[3] : "captures");
        Files.createDirectories(dossierCaptures);

        final byte[][] derniereReponseBrute = new byte[1][];
        final String[] dernierContentType = new String[1];
        HttpClient hc = HttpClient.newHttpClient();

        HttpServer proxyCapture = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        int portCapture = proxyCapture.getAddress().getPort();
        proxyCapture.createContext("/hotel", (HttpExchange exchange) -> {
            try {
                byte[] requeteBytes = exchange.getRequestBody().readAllBytes();
                String reqContentType = exchange.getRequestHeaders().getFirst("Content-Type");

                HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(urlCible))
                    .POST(HttpRequest.BodyPublishers.ofByteArray(requeteBytes));
                if (reqContentType != null) {
                    reqBuilder.header("Content-Type", reqContentType);
                }
                String soapAction = exchange.getRequestHeaders().getFirst("SOAPAction");
                if (soapAction != null) {
                    reqBuilder.header("SOAPAction", soapAction);
                }
                HttpResponse<byte[]> resp = hc.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofByteArray());
                derniereReponseBrute[0] = resp.body();
                dernierContentType[0] = resp.headers().firstValue("Content-Type").orElse("application/octet-stream");

                resp.headers().map().forEach((k, vals) -> {
                    if (!k.equalsIgnoreCase("Content-Length") && !k.equalsIgnoreCase("Transfer-Encoding")) {
                        vals.forEach(v -> exchange.getResponseHeaders().add(k, v));
                    }
                });
                exchange.sendResponseHeaders(resp.statusCode(), resp.body().length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(resp.body());
                }
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                exchange.sendResponseHeaders(500, -1);
            }
        });
        proxyCapture.start();

        try {
            ClientSoapHotel client = new ClientSoapHotel("http://127.0.0.1:" + portCapture + "/hotel");

            long t0 = System.nanoTime();
            byte[] imgSansMtom = client.recupererPhotoChambre(agence, chambre, false);
            long msSansMtom = (System.nanoTime() - t0) / 1_000_000L;
            byte[] brutSansMtom = derniereReponseBrute[0];
            String ctSansMtom = dernierContentType[0];
            Files.write(dossierCaptures.resolve("photo_sans_mtom_ch" + chambre + ".bin"), brutSansMtom);
            Files.write(dossierCaptures.resolve("photo_originale_ch" + chambre + ".png"), imgSansMtom);

            long t1 = System.nanoTime();
            byte[] imgAvecMtom = client.recupererPhotoChambre(agence, chambre, true);
            long msAvecMtom = (System.nanoTime() - t1) / 1_000_000L;
            byte[] brutAvecMtom = derniereReponseBrute[0];
            String ctAvecMtom = dernierContentType[0];
            Files.write(dossierCaptures.resolve("photo_avec_mtom_ch" + chambre + ".bin"), brutAvecMtom);

            System.out.println("=== Comparaison photo chambre " + chambre + " ===");
            System.out.println("Taille image PNG originale : " + imgSansMtom.length + " octets");
            System.out.println("Sans MTOM (Base64 inline)  : " + brutSansMtom.length + " octets | " + msSansMtom + " ms | Content-Type: " + ctSansMtom);
            System.out.println("Avec MTOM (MIME/XOP)       : " + brutAvecMtom.length + " octets | " + msAvecMtom + " ms | Content-Type: " + ctAvecMtom);
            System.out.println("Images identiques          : " + Arrays.equals(imgSansMtom, imgAvecMtom));
            System.out.println("Fichiers enregistres dans  : " + dossierCaptures.toAbsolutePath());
        } finally {
            proxyCapture.stop(0);
        }
    }
}
