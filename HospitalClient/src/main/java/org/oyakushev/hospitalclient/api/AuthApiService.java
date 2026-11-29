package org.oyakushev.hospitalclient.api;

import com.google.gson.Gson;
import org.oyakushev.hospitalclient.HospitalApplication;
import org.oyakushev.hospitalclient.dto.*;

import java.io.IOException;
import java.net.http.HttpRequest;

public class AuthApiService {
    private static final String BASE_URL = "api/";

    private final Gson gson;
    private final ApiClient apiClient;

    public AuthApiService() {
        gson = HospitalApplication.getInstance().getGson();
        apiClient = ApiClient.Instance;
    }

    public MessageResponse getStatus() throws IOException, InterruptedException {
        HttpRequest request = apiClient.preBuildRequest(BASE_URL+"status").GET().build();

        return gson.fromJson(apiClient.sendAndGetBody(request).orElseThrow(), MessageResponse.class);
    }

    public PersonalResponse loginUser(AuthRequest authRequest) throws IOException, InterruptedException {
        apiClient.httpBasicAuth(authRequest.getUsername(), authRequest.getPassword());
        HttpRequest request = apiClient.preBuildRequest(BASE_URL+"personal/current")
                .GET()
                .build();

        return gson.fromJson(apiClient.sendAndGetBody(request).orElseThrow(), PersonalResponse.class);
    }

    public MessageResponse logout() {
        apiClient.clearAuthToken();

        return new MessageResponse("Done");
    }

    public MessageResponse changePassword(ChangePasswordRequest changePasswordRequest) throws IOException, InterruptedException {
        HttpRequest request = apiClient.preBuildRequest(BASE_URL+"password")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(changePasswordRequest)))
                .build();

        return gson.fromJson(apiClient.sendAndGetBody(request).orElseThrow(), MessageResponse.class);
    }
}
