package org.isp.parcel.registry;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.isp.parcel.model.Parcel;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
public class ParcelRegistryResourceTest {

    @Test
    public void testRegisterParcel() {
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
            .body("sender", is("John Doe"));
    }
}
