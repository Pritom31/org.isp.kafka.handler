package org.isp.parcel.registry;

import io.smallrye.mutiny.Uni;
import io.smallrye.reactive.messaging.kafka.Record;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.isp.parcel.model.Error;
import org.isp.parcel.model.Parcel;

import java.util.UUID;

@Slf4j
@Path("/registry")
@Produces(MediaType.APPLICATION_JSON)
public class ParcelRegistryResource {

    @Inject
    @Channel("parcel-registered")
    Emitter<Record<String, Parcel>> emitter;

    @POST
    @Path("/parcels")
    @RolesAllowed("admin")
    public Uni<Response> registerParcel(@Valid @NotNull Parcel parcel) {
        log.info("Registering new parcel from {} to {}", parcel.getSender(), parcel.getRecipient());
        
        return Uni.createFrom().item(() -> {
            if (parcel.getWeight() == null || parcel.getWeight() <= 0) {
                return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Error.builder().code("INVALID_WEIGHT").message("Weight must be greater than 0").build())
                    .build();
            }

            String parcelId = UUID.randomUUID().toString();
            parcel.setId(parcelId);
            parcel.setStatus(Parcel.StatusEnum.REGISTERED);

            try {
                emitter.send(Record.of(parcelId, parcel));
                log.info("Parcel {} registered successfully", parcelId);
                return Response.status(Response.Status.CREATED).entity(parcel).build();
            } catch (Exception e) {
                log.error("Error registering parcel", e);
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Error.builder().code("REGISTRATION_FAILED").message("Failed to register parcel").build())
                    .build();
            }
        });
    }
}
