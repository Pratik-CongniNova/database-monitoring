import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class PrometheusMetricCheck {
    public static void main(String[] args) throws Exception {
        String[] queries = {
            "up",
            "node_memory_MemAvailable_bytes",
            "node_cpu_seconds_total",
            "pg_up",
            "pg_stat_database_numbackends"
        };

        HttpClient client = HttpClient.newHttpClient();

        for (String query : queries) {
            String encoded = URLEncoder.encode(query, StandardCharsets.UTF_8);
            String url = "http://localhost:9090/api/v1/query?query=" + encoded;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(
                    request, HttpResponse.BodyHandlers.ofString());

            System.out.println("\n===== " + query + " =====");
            System.out.println("HTTP Status: " + response.statusCode());
            System.out.println(response.body());
        }
    }
}
