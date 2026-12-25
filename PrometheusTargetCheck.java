import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class PrometheusTargetCheck {
    public static void main(String[] args) throws Exception {
        String url = "http://localhost:9090/api/v1/targets";

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request, HttpResponse.BodyHandlers.ofString());

        System.out.println("Prometheus HTTP Status: " + response.statusCode());
        System.out.println("===== PROMETHEUS TARGETS =====");
        System.out.println(response.body());
    }
}
