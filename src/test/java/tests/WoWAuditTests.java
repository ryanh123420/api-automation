package tests;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.json.JSONObject;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class WoWAuditTests {
    public static int charId;

    @BeforeClass
    public void setup() {
        baseURI = "https://wowaudit.com";
        String apiToken = System.getenv("WOW_AUDIT_API_KEY");
        requestSpecification = new RequestSpecBuilder()
                .addHeader("Authorization", "Bearer " + apiToken)
                .build();

        //Information for the character I want to add
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("name", "Toastboots");
        jsonObject.put("realm", "Zul'jin");
        jsonObject.put("role", "Heal");
        jsonObject.put("rank", "Alt");
        jsonObject.put("note", "API Test character");

        //Add the test character to the roster, save the generated ID for later
        charId =
        given()
                .header("Content-Type", "application/json")
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(jsonObject.toString())
        .when()
                .post("/v1/characters")
        .then()
                .log().all()
                .statusCode(200)
        .extract()
                .path("id");
    }

    @AfterClass
    public void teardown() {
        //Delete the test character
        String result =
        given()
                .pathParam("id", charId)
        .when()
                .delete("/v1/characters/{id}")
        .then()
                .statusCode(200).extract().path("result");
            System.out.println(result);
    }

    /**
     * Get details on the raid team
     */
    @Test
    public void getTeamInfo() {
        given()
                .log().all()
        .when()
                .get("/v1/team")
        .then()
                .log().all()
                .statusCode(200)
                .body("name", equalTo("Raid Characters"))
                .body("id", equalTo(68187))
                .body("guild_name", equalTo("Agency"))
                .body("url", equalTo("https://wowaudit.com/us/zuljin/agency/raid-characters"));
    }

    /**
     * Add my test character (shaman alt) to the roster for tracking.
     */

    @Test()
    public void updateRosterChar() {
        //Information for the character I want to add
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("role", "Ranged");
        jsonObject.put("rank", "Social");
        jsonObject.put("note", "API Test character updated");

        given()
                .pathParam("id", charId)
                .header("Content-Type", "application/json")
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(jsonObject.toString())
                .log().all()
        .when()
                .put("/v1/characters/{id}")
        .then()
                .log().all()
                .statusCode(200)
                .body("result", equalTo("Character updated"));
    }
}
