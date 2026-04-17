package org.isp.parcel.delivery;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.isp.parcel.model.Parcel;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

@QuarkusTest
public class ParcelDeliveryResourceTest {

    @Test
    public void testDeliverParcelNotFound() {
        given()
            .contentType(ContentType.JSON)
            .when().post("/delivery/parcels/invalid-id/deliver")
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
