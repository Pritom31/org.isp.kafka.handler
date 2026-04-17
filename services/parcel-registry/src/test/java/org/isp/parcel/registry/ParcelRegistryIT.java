package org.isp.parcel.registry;

import io.quarkus.test.junit.QuarkusIntegrationTest;
import io.restassured.http.ContentType;
import org.isp.parcel.model.Parcel;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.notNullValue;

@QuarkusIntegrationTest
@Testcontainers
public class ParcelRegistryIT {

    @Container
    static KafkaContainer kafka = new KafkaContainer("apache/kafka:3.7.0");

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");

    @Test
    public void testRegisterParcelIntegration() {
        Parcel parcel = new Parcel();
        parcel.setSender("John Doe");
        parcel.setRecipient("Jane Doe");
        parcel.setPostalCode("12345");
        parcel.setSize(Parcel.SizeEnum.SMALL);
        parcel.setWeight(1.5f);
        parcel.setUrgency(Parcel.UrgencyEnum.LOW);

        given()
            .contentType(ContentType.JSON)
            .body(parcel)
            .when().post("/registry/parcels")
            .then()
            .statusCode(201)
            .body("id", notNullValue());
    }
}
