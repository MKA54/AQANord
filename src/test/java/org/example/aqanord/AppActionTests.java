package org.example.aqanord;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.example.mock.WireMockBaseTest;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.function.Executable;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Epic("Сессии пользователей")
@Feature("Обработка действий пользователя (LOGIN / ACTION / LOGOUT)")
class AppActionTests extends WireMockBaseTest {
    private final String token = "12B3C3D4E5F61718293A4B5C6D7E8F10";
    private final String apiKey = "qazWSXedc";
    private final String endPointUrl = "http://localhost:8080";
    private final AppApiClient appClient = new AppApiClient(endPointUrl, apiKey);
    private final AppRequestEndPointTests appValidation = new AppRequestEndPointTests(appClient);
    private final AppApiClient apiClient = new AppApiClient(endPointUrl, apiKey);

    private List<Executable> checks;

    @Test
    @Order(1)
    @DisplayName("01. Тестирование: LOGIN")
    void login() {
        Actions action = Actions.LOGIN;
        checks = new ArrayList<>();

        checkApiKey(action);

        checkToken(action);

        loginSuccess();

        checkApiKey(action);

        checks.add(() -> assertEquals(HttpStatus.CONFLICT, appValidation.requestEndPointTest(apiClient, action,
                token, "Повторная регистрация token")));

        logoutSuccess();

        assertAll("Проверка всех шагов " + action + ": ", checks);
        checks = null;
    }

    @Test
    @Order(2)
    @DisplayName("02. Тестирование: ACTION")
    void action() {
        Actions action = Actions.ACTION;
        checks = new ArrayList<>();

        checkApiKey(action);

        checkToken(action);

        loginSuccess();

        checkAction();

        checkApiKey(action);

        actionSuccess(action, "/doAction");

        logoutSuccess();

        assertAll("Проверка всех шагов " + action + ": ", checks);
        checks = null;
    }

    @Test
    @Order(3)
    @DisplayName("03. Тестирование: LOGOUT")
    void logout() {
        Actions action = Actions.LOGOUT;
        checks = new ArrayList<>();

        checkApiKey(action);

        checkToken(action);

        loginSuccess();

        checkApiKey(action);

        logoutSuccess();

        assertAll("Проверка всех шагов " + action + ": ", checks);
        checks = null;
    }

    void checkToken(Actions action) {
        for (int j = 0; j < 6; ++j) {
            switch (j) {
                case 0:
                    checks.add(() -> assertEquals(HttpStatus.BAD_REQUEST, appValidation.requestEndPointTest(apiClient, action,
                            null, "Невалидный token: " + null)));
                    break;
                case 1:
                    checks.add(() -> assertEquals(HttpStatus.BAD_REQUEST, appValidation.requestEndPointTest(apiClient, action,
                            "", "Невалидный token: \"\"")));
                    break;
                case 2:
                    checks.add(() -> assertEquals(HttpStatus.BAD_REQUEST, appValidation.requestEndPointTest(apiClient, action,
                            " ", "Невалидный token: \" \"")));
                    break;
                case 3:
                    String invalidToken31Character = "2B3C3D4E5F61718293A4B5C6D7E8F10";
                    checks.add(() -> assertEquals(HttpStatus.BAD_REQUEST, appValidation.requestEndPointTest(apiClient, action,
                            invalidToken31Character,
                            "Невалидный token, 31 символ: " + invalidToken31Character)));
                    break;
                case 4:
                    String invalidToken33Character = "112B3C3D4E5F61718293A4B5C6D7E8F10";
                    checks.add(() -> assertEquals(HttpStatus.BAD_REQUEST, appValidation.requestEndPointTest(apiClient, action,
                            invalidToken33Character,
                            "Невалидный token, 33 символа: " + invalidToken33Character)));
                    break;
                default:
                    String invalidTokenSpecialCharacter = "12B3C3D4E5F61718293A4B5C6D7E8F!0";
                    checks.add(() -> assertEquals(HttpStatus.BAD_REQUEST, appValidation.requestEndPointTest(apiClient, action,
                            invalidTokenSpecialCharacter,
                            "Невалидный token: " + invalidTokenSpecialCharacter)));
                    break;
            }
        }
    }

    void checkApiKey(Actions action) {
        String invalidApiKey = "qazWSXedT";
        checks.add(() -> assertEquals(HttpStatus.UNAUTHORIZED, appValidation.requestEndPointTest(new AppApiClient(endPointUrl,
                        invalidApiKey), action, token,
                "Невалидный apiKey: " + invalidApiKey)));
    }

    void checkAction() {
        checks.add(() -> assertEquals(HttpStatus.BAD_REQUEST, appValidation.requestEndPointTest(apiClient, Actions.LOGIN1,
                token, "Невалидный action: " + Actions.LOGIN1)));

        checks.add(() -> assertEquals(HttpStatus.BAD_REQUEST, appValidation.requestEndPointTest(apiClient, null,
                token, "Невалидный action: " + null)));
    }

    void loginSuccess() {
        checks.add(() -> assertEquals(HttpStatus.OK, appValidation.loginSuccess(Actions.LOGIN, "/auth", token,
                "Успешная авторизация " + Actions.LOGIN + ", url " + "/auth")));
    }

    void actionSuccess(Actions action, String endpoint) {
        checks.add(() -> assertEquals(HttpStatus.OK, appValidation.loginSuccess(action, endpoint, token,
                "Действие " + action + ", url " + endpoint)));
    }

    void logoutSuccess() {
        checks.add(() -> assertEquals(HttpStatus.OK, appValidation.requestEndPointTest(apiClient, Actions.LOGOUT,
                token, "Успешный LOGOUT")));
    }
}