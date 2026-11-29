package org.oyakushev.hospitalclient.api;

import org.oyakushev.hospitalclient.HospitalApplication;
import org.oyakushev.hospitalclient.dto.MessageResponse;

import java.io.IOException;
import java.net.Authenticator;
import java.net.PasswordAuthentication;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;

public enum ApiClient {
    Instance;

    private static final String BASE_URL = "http://localhost:8080/";
    private static final Duration DEFAULT_TIMEOUT = Duration.ofMinutes(1);

    private HttpClient httpClient;

    ApiClient() {
        httpClient = preBuildClient().build();
    }

    private HttpClient.Builder preBuildClient() {
        return HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(20));
    }

    HttpRequest.Builder preBuildRequest(String apiEndpointUrl) {
        return HttpRequest.newBuilder()
                .uri(URI.create(ApiClient.BASE_URL+apiEndpointUrl))
                .timeout(DEFAULT_TIMEOUT)
                .header("Content-Type", "application/json");
    }

    void httpBasicAuth(String uname, String password) {
        httpClient = preBuildClient()
                .authenticator(new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(uname, password.toCharArray());
                    }
                })
                .build();
    }

    Optional<String> sendAndGetBody(HttpRequest request) throws IOException, InterruptedException {
        System.out.println("\nRequest\n" + request.method() + "\n" + request.uri().toString());
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println("\nResponse\n" + response.statusCode() + "\n" + response.body());

        if (response.body() != null && response.statusCode() == 200) {
            return Optional.of(response.body());
        } else if (response.statusCode() >= 400 && response.statusCode() < 500) {
            MessageResponse errorMessageResponse =
                    HospitalApplication.getInstance().getGson().fromJson(response.body(), MessageResponse.class);

            throw new IOException(errorMessageResponse.getMessage());
        } else {
            return Optional.empty();
        }
    }

    void clearAuthToken() {
        httpClient = preBuildClient().build();
    }
}
