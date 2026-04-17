package org.isp.parcel.sorting;

import io.smallrye.mutiny.Uni;
import io.smallrye.reactive.messaging.kafka.Record;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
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
import org.isp.parcel.model.SortCriteria;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

@Slf4j
@Path("/sorting")
@Produces(MediaType.APPLICATION_JSON)
public class ParcelSortingResource {

    private final Map<String, Parcel> parcels = new ConcurrentHashMap<>();

    @Inject
    @Channel("parcel-sorted")
    Emitter<Record<String, Parcel>> emitter;

    @Incoming("parcel-registered")
    public void onParcelRegistered(Record<String, Parcel> record) {
        log.info("Received parcel-registered event for ID: {}", record.key());
        parcels.put(record.key(), record.value());
    }

    @POST
    @Path("/parcels/{id}/sort")
    @RolesAllowed("operator")
    public Uni<Response> sortParcel(@PathParam("id") String id, @Valid SortCriteria sortCriteria) {
        log.info("Attempting to sort parcel with ID: {}", id);
        
        return Uni.createFrom().item(() -> {
            Parcel parcel = parcels.get(id);
            if (parcel == null) {
                log.warn("Parcel not found with ID: {}", id);
                return Response.status(Response.Status.NOT_FOUND)
                    .entity(Error.builder().code("PARCEL_NOT_FOUND").message("Parcel with ID " + id + " not found").build())
                    .build();
            }
            
            try {
                if (matchesCriteria(parcel, sortCriteria)) {
                    parcel.setStatus(Parcel.StatusEnum.SORTED);
                    emitter.send(Record.of(id, parcel));
                    log.info("Parcel {} sorted successfully", id);
                    return Response.ok().build();
                } else {
                    log.warn("Parcel {} does not match sorting criteria", id);
                    return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Error.builder().code("CRITERIA_MISMATCH").message("Parcel does not match sorting criteria").build())
                        .build();
                }
            } catch (Exception e) {
                log.error("Error sorting parcel {}", id, e);
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Error.builder().code("SORTING_FAILED").message("Failed to sort parcel").build())
                    .build();
            }
        });
    }

    private boolean matchesCriteria(Parcel parcel, SortCriteria criteria) {
        // Implement sorting logic based on postal code, size, weight, urgency
        if (criteria.getPostalCode() != null && !parcel.getPostalCode().equals(criteria.getPostalCode())) {
            return false;
        }
        if (criteria.getSize() != null && !parcel.getSize().toString().equals(criteria.getSize())) {
            return false;
        }
        if (criteria.getWeight() != null && !parcel.getWeight().equals(criteria.getWeight())) {
            return false;
        }
        if (criteria.getUrgency() != null && !parcel.getUrgency().toString().equals(criteria.getUrgency())) {
            return false;
        }
        return true;
    }
}
