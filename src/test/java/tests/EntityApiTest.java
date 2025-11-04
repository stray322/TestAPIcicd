package tests;

import io.qameta.allure.*;
import models.Addition;
import models.Entity;
import org.testng.annotations.Test;
import utils.APIEndpoints;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Epic("API Тесты для работы с сущностями")
@Feature("CRUD операций с сущностями")
public class EntityApiTest extends BaseTest {

    private Entity createTestEntity() {
        return Entity.builder()
                .title("Test Entity " + System.currentTimeMillis())
                .verified(true)
                .importantNumbers(List.of(1, 2, 3))
                .addition(Addition.builder()
                        .additionalInfo("Тестовые данные")
                        .additionalNumber(42)
                        .build())
                .build();
    }

    private Integer createEntityAndGetId(Entity entity) {
        String response = given()
                .spec(requestSpec)
                .body(entity)
                .when()
                .post(APIEndpoints.CREATE_ENDPOINT)
                .then()
                .statusCode(200)
                .body(notNullValue())
                .extract()
                .body()
                .asString();

        return Integer.parseInt(response);
    }

    @Test
    @Story("Создание сущности")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Проверка создания новой сущности")
    public void createEntityTest() {
        Entity testEntity = createTestEntity();
        Integer entityId = createEntityAndGetId(testEntity);

        // Проверяем, что сущность создалась и доступна
        given()
                .spec(requestSpec)
                .pathParam("id", entityId)
                .when()
                .get(APIEndpoints.GET_ENDPOINT)
                .then()
                .statusCode(200)
                .body("title", equalTo(testEntity.getTitle()))
                .body("verified", equalTo(testEntity.getVerified()));

        // Очистка
        given()
                .spec(requestSpec)
                .pathParam("id", entityId)
                .delete(APIEndpoints.DELETE_ENDPOINT)
                .then()
                .statusCode(204);
    }

    @Test
    @Story("Чтение сущности")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка получения данных сущности")
    public void getEntityTest() {
        Entity testEntity = createTestEntity();
        Integer entityId = createEntityAndGetId(testEntity);

        given()
                .spec(requestSpec)
                .pathParam("id", entityId)
                .when()
                .get(APIEndpoints.GET_ENDPOINT)
                .then()
                .statusCode(200)
                .body("title", equalTo(testEntity.getTitle()))
                .body("verified", equalTo(testEntity.getVerified()))
                .body("important_numbers", not(empty()))
                .body("addition.additional_info", equalTo(testEntity.getAddition().getAdditionalInfo()));

        // Очистка
        given()
                .spec(requestSpec)
                .pathParam("id", entityId)
                .delete(APIEndpoints.DELETE_ENDPOINT)
                .then()
                .statusCode(204);
    }

    @Test
    @Story("Обновление сущности")
    @Severity(SeverityLevel.NORMAL)
    @Description("Проверка обновления данных сущности")
    public void updateEntityTest() {
        // Создаем сущность для обновления
        Entity testEntity = createTestEntity();
        Integer entityId = createEntityAndGetId(testEntity);

        // Подготовка данных для обновления
        Entity updateData = testEntity.toBuilder()
                .title("Обновленный заголовок")
                .verified(false)
                .importantNumbers(List.of(4, 5, 6))
                .build();

        // Выполняем обновление
        given()
                .spec(requestSpec)
                .pathParam("id", entityId)
                .body(updateData)
                .when()
                .patch(APIEndpoints.UPDATE_ENDPOINT)
                .then()
                .statusCode(204);

        // Проверяем, что данные обновились
        given()
                .spec(requestSpec)
                .pathParam("id", entityId)
                .when()
                .get(APIEndpoints.GET_ENDPOINT)
                .then()
                .statusCode(200)
                .body("title", equalTo("Обновленный заголовок"))
                .body("verified", equalTo(false))
                .body("important_numbers", contains(4, 5, 6));

        // Очистка
        given()
                .spec(requestSpec)
                .pathParam("id", entityId)
                .delete(APIEndpoints.DELETE_ENDPOINT)
                .then()
                .statusCode(204);
    }

    @Test
    @Story("Удаление сущности")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка удаления сущности")
    public void deleteEntityTest() {
        Entity testEntity = createTestEntity();
        Integer entityId = createEntityAndGetId(testEntity);

        // Проверяем, что сущность существует перед удалением
        given()
                .spec(requestSpec)
                .pathParam("id", entityId)
                .when()
                .get(APIEndpoints.GET_ENDPOINT)
                .then()
                .statusCode(200);

        // Удаляем сущность
        given()
                .spec(requestSpec)
                .pathParam("id", entityId)
                .when()
                .delete(APIEndpoints.DELETE_ENDPOINT)
                .then()
                .statusCode(204);

        // Проверяем, что сущность больше не доступна
        // Согласно Swagger, при запросе несуществующей сущности возвращается 500
        given()
                .spec(requestSpec)
                .pathParam("id", entityId)
                .when()
                .get(APIEndpoints.GET_ENDPOINT)
                .then()
                .statusCode(500);
    }

    @Test
    @Story("Список сущностей")
    @Severity(SeverityLevel.MINOR)
    @Description("Проверка получения списка сущностей")
    public void getAllEntitiesTest() {
        // Согласно Swagger, GET ALL возвращает массив EntityResponse
        // Используем параметры из Swagger: page и perPage
        given()
                .spec(requestSpec)
                .queryParam("page", 1)
                .queryParam("perPage", 10)
                .when()
                .get(APIEndpoints.GET_ALL_ENDPOINT)
                .then()
                .statusCode(200)
                .body("", is(notNullValue())) // Проверяем, что ответ не пустой
                .body("size()", greaterThanOrEqualTo(0)); // Проверяем, что это массив (может быть пустым)
    }
}
