package tests;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.*;
import static io.restassured.matcher.RestAssuredMatchers.*;
import static org.hamcrest.Matchers.*;

public class Tests {

    @BeforeClass
    public void setup() {
        baseURI = "https://wowaudit.com";

        String apiToken = System.getenv("WOW_AUDIT_API_KEY");
        requestSpecification = new RequestSpecBuilder()
                .addHeader("Authorization", "Bearer " + apiToken)
                .build();
    }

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
}
