package org.example.aqanord;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.example.mock.WireMockBaseTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Epic("Сессии пользователей")
@Feature("Обработка действий пользователя (LOGIN / ACTION / LOGOUT)")
class AppActionTests extends WireMockBaseTest {
    private final String token = "12B3C3D4E5F61718293A4B5C6D7E8F10";
    private final String apiKey = "qazWSXedc";
    private final String endPointUrl = "http://localhost:8080";
    private final AppApiClient appClient = new AppApiClient(endPointUrl, apiKey);
    private final AppRequestEndPointTests appValidation = new AppRequestEndPointTests(appClient);

    @Test
    @DisplayName("Тестирование: LOGIN -> ACTION -> LOGOUT")
    void actions() {
        Actions action;

        AppApiClient apiClient = new AppApiClient(endPointUrl, apiKey);

        for (int i = 0; i < 3; ++i) {
            if (i == 0) {
                action = Actions.LOGIN;
            } else if (i == 1) {
                action = Actions.ACTION;
            } else {
                action = Actions.LOGOUT;
            }

            AppApiClient invalidApiKey = new AppApiClient(endPointUrl, "qazWSXedT");
            assertEquals(HttpStatus.UNAUTHORIZED, appValidation.requestEndPointTest(invalidApiKey, action, token,
                    "Невалидный apiKey: " + invalidApiKey));

            for (int j = 0; j < 6; ++j) {
                switch (j) {
                    case 0:
                        assertEquals(HttpStatus.BAD_REQUEST, appValidation.requestEndPointTest(apiClient, action,
                                null, "Невалидный token: " + null));
                        break;
                    case 1:
                        assertEquals(HttpStatus.BAD_REQUEST, appValidation.requestEndPointTest(apiClient, action,
                                "", "Невалидный token: \"\""));
                        break;
                    case 2:
                        assertEquals(HttpStatus.BAD_REQUEST, appValidation.requestEndPointTest(apiClient, action,
                                " ", "Невалидный token: \" \""));
                        break;
                    case 3:
                        String invalidToken31Character = "2B3C3D4E5F61718293A4B5C6D7E8F10";
                        assertEquals(HttpStatus.BAD_REQUEST, appValidation.requestEndPointTest(apiClient, action,
                                invalidToken31Character,
                                "Невалидный token, 31 символ: " + invalidToken31Character));
                        break;
                    case 4:
                        String invalidToken33Character = "112B3C3D4E5F61718293A4B5C6D7E8F10";
                        assertEquals(HttpStatus.BAD_REQUEST, appValidation.requestEndPointTest(apiClient, action,
                                invalidToken33Character,
                                "Невалидный token, 33 символа: " + invalidToken33Character));
                        break;
                    default:
                        String invalidTokenSpecialCharacter = "12B3C3D4E5F61718293A4B5C6D7E8F!0";
                        assertEquals(HttpStatus.BAD_REQUEST, appValidation.requestEndPointTest(apiClient, action,
                                invalidTokenSpecialCharacter,
                                "Невалидный token: " + invalidTokenSpecialCharacter));
                        break;
                }
            }

            assertEquals(HttpStatus.BAD_REQUEST, appValidation.requestEndPointTest(apiClient, Actions.LOGIN1,
                    token, "Невалидный action: " + Actions.LOGIN1));

            if (action.name().equals("LOGIN") || action.name().equals("ACTION")) {
                String url = action.name().equals("LOGIN") ? "/auth" : "/doAction";
                assertEquals(HttpStatus.OK, appValidation.loginSuccess(action, url, token,
                        "Успешная авторизация, действие " + action + ", url " + url));
            }

            if (action.name().equals("LOGIN")) {
                assertEquals(HttpStatus.CONFLICT, appValidation.requestEndPointTest(apiClient, action,
                        token, "Повторная регистрация token"));
            }

            if (action.name().equals("LOGOUT")) {
                assertEquals(HttpStatus.OK, appValidation.requestEndPointTest(apiClient, action,
                        token, "Успешный LOGOUT"));
            }
        }
    }
}