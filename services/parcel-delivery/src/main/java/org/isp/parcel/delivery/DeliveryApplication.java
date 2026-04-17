package org.isp.parcel.delivery;

import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.annotations.QuarkusMain;

@QuarkusMain
public class DeliveryApplication {

    public static void main(String[] args) {
        Quarkus.run(args);
    }
}
