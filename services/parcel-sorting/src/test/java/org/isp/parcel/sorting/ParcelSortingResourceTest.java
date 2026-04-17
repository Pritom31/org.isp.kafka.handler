package org.isp.parcel.sorting;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.isp.parcel.model.SortCriteria;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

@QuarkusTest
public class ParcelSortingResourceTest {

    @Test
    public void testSortParcelNotFound() {
        SortCriteria criteria = SortCriteria.builder()
            .postalCode("12345")
            .size("MEDIUM")
            .weight(2.5f)
            .urgency("HIGH")
            .build();

        given()
            .contentType(ContentType.JSON)
            .body(criteria)
            .when().post("/sorting/parcels/invalid-id/sort")
            .then()
            .statusCode(404);
    }

    @Test
    public void testHealthCheck() {
        given()
            .when().get("/q/health")
            .then()
            .statusCode(200);
    }
}
