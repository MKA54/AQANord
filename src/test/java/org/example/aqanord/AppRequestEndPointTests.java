package org.example.aqanord;

import com.github.tomakehurst.wiremock.client.WireMock;
import io.qameta.allure.Step;
import org.example.mock.WireMockBaseTest;
import org.springframework.http.HttpStatusCode;

public class AppRequestEndPointTests extends WireMockBaseTest {
    private final AppApiClient appClient;

    public AppRequestEndPointTests(AppApiClient appClient) {
        this.appClient = appClient;
    }

    @Step("Тест: {testDescription}")
    HttpStatusCode requestEndPointTest(AppApiClient appClient, Actions action,
                                       String token, String testDescription) {
        return appClient.sendEndpointRequest(
                "token=" + token + "&action=" + action
        ).getStatusCode();
    }

    @Step("{testDescription}")
    HttpStatusCode loginSuccess(Actions action, String url, String token, String testDescription) {
        wireMockServer.resetAll();

        wireMockServer.stubFor(WireMock.post(url)
                .withHeader("Content-Type", WireMock.containing("application/x-www-form-urlencoded"))
                .withHeader("Accept", WireMock.containing("application/json"))
                .withRequestBody(WireMock.containing("token="))
                .willReturn(WireMock.okJson("{\"result\": \"OK\"}")));

        HttpStatusCode httpStatusCode = appClient.sendEndpointRequest("token=" + token + "&action=" + action).getStatusCode();
        wireMockServer.verify(WireMock.postRequestedFor(WireMock.urlEqualTo(url)));

        return httpStatusCode;
    }
}