package tests;

import config.TestConfig;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class YandexDiskTests {

    private static final String BASE_URL = "https://cloud-api.yandex.net/v1/disk";

    @Test
    public void testGetDiskInfo() {    // GET
        Response response = given()
                .header("Authorization", "OAuth " + TestConfig.getToken())
                .when()
                .get(BASE_URL + "/")
                .then()
                .statusCode(200)
                .extract().response();

        assertTrue(response.jsonPath().getLong("total_space") > 0);
        System.out.println("Total space: " + response.jsonPath().getLong("total_space"));
    }

    @Test
    public void testCreateFolder() {    //PUT (создание папаки)
        String folderName = "test_folder_" + System.currentTimeMillis();

        // создаём папку
        given()
                .header("Authorization", "OAuth " + TestConfig.getToken())
                .queryParam("path", folderName)
                .when()
                .put(BASE_URL + "/resources")
                .then()
                .statusCode(201);  // просто проверяем статус

        // проверяем, что папка появилась (GET /resources)
        given()
                .header("Authorization", "OAuth " + TestConfig.getToken())
                .queryParam("path", folderName)
                .when()
                .get(BASE_URL + "/resources")
                .then()
                .statusCode(200);  // если папка есть — вернёт 200

        // удаляем
        given()
                .header("Authorization", "OAuth " + TestConfig.getToken())
                .queryParam("path", folderName)
                .when()
                .delete(BASE_URL + "/resources")
                .then()
                .statusCode(204);
    }

    @Test
    public void testUploadFile() {    //POST (фактически загрузка через PUT по полученному URL)
        String fileName = "test_file_" + System.currentTimeMillis() + ".txt";
        String filePath = "/" + fileName;

        // получаем URL для загрузки
        Response response = given()
                .header("Authorization", "OAuth " + TestConfig.getToken())
                .queryParam("path", filePath)
                .when()
                .get(BASE_URL + "/resources/upload")
                .then()
                .statusCode(200)
                .extract().response();

        String uploadUrl = response.jsonPath().getString("href");

        // загружаем файл
        given()
                .header("Authorization", "OAuth " + TestConfig.getToken())
                .contentType("text/plain")
                .body("Hello, Yandex Disk!")
                .when()
                .put(uploadUrl)
                .then()
                .statusCode(201);

        // проверяем, что файл существует
        Response checkResponse = given()
                .header("Authorization", "OAuth " + TestConfig.getToken())
                .queryParam("path", filePath)
                .when()
                .get(BASE_URL + "/resources")
                .then()
                .statusCode(200)
                .extract().response();

        assertTrue(checkResponse.jsonPath().getString("name").contains(fileName));

        // удаляем файл после теста
        given()
                .header("Authorization", "OAuth " + TestConfig.getToken())
                .queryParam("path", filePath)
                .when()
                .delete(BASE_URL + "/resources")
                .then()
                .statusCode(204);
    }

    @Test
    public void testDeleteFolder() {    //DELETE
        String folderName = "test_folder_to_delete_" + System.currentTimeMillis();

        // создаём папку
        given()
                .header("Authorization", "OAuth " + TestConfig.getToken())
                .queryParam("path", folderName)
                .when()
                .put(BASE_URL + "/resources")
                .then()
                .statusCode(201);

        // удаляем её
        Response response = given()
                .header("Authorization", "OAuth " + TestConfig.getToken())
                .queryParam("path", folderName)
                .when()
                .delete(BASE_URL + "/resources")
                .then()
                .statusCode(204)
                .extract().response();

        // проверяем, что папка действительно удалена
        given()
                .header("Authorization", "OAuth " + TestConfig.getToken())
                .queryParam("path", folderName)
                .when()
                .get(BASE_URL + "/resources")
                .then()
                .statusCode(404); // не найдено
    }


}