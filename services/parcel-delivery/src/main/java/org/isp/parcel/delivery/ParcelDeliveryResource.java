package org.isp.parcel.delivery;

import io.smallrye.mutiny.Uni;
import io.smallrye.reactive.messaging.kafka.Record;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.isp.parcel.model.Error;
import org.isp.parcel.model.Parcel;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

@Slf4j
@Path("/delivery")
@Produces(MediaType.APPLICATION_JSON)
public class ParcelDeliveryResource {

    private final Map<String, Parcel> parcels = new ConcurrentHashMap<>();

    @Inject
    @Channel("parcel-delivered")
    Emitter<Record<String, Parcel>> emitter;

    @Incoming("parcel-registered")
    public void onParcelRegistered(Record<String, Parcel> record) {
        log.info("Received parcel-registered event for ID: {}", record.key());
        parcels.put(record.key(), record.value());
    }

    @Incoming("parcel-sorted")
    public void onParcelSorted(Record<String, Parcel> record) {
        log.info("Received parcel-sorted event for ID: {}", record.key());
        parcels.put(record.key(), record.value());
    }

    @POST
    @Path("/parcels/{id}/deliver")
    @RolesAllowed("courier")
    public Uni<Response> deliverParcel(@PathParam("id") String id) {
        log.info("Attempting to deliver parcel with ID: {}", id);
        
        return Uni.createFrom().item(() -> {
            Parcel parcel = parcels.get(id);
            if (parcel == null) {
                log.warn("Parcel not found with ID: {}", id);
                return Response.status(Response.Status.NOT_FOUND)
                    .entity(Error.builder().code("PARCEL_NOT_FOUND").message("Parcel with ID " + id + " not found").build())
                    .build();
            }
            
            try {
                parcel.setStatus(Parcel.StatusEnum.DELIVERED);
                emitter.send(Record.of(id, parcel));
                log.info("Parcel {} marked as delivered", id);
                return Response.ok().build();
            } catch (Exception e) {
                log.error("Error delivering parcel {}", id, e);
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Error.builder().code("DELIVERY_FAILED").message("Failed to deliver parcel").build())
                    .build();
            }
        });
    }
}
