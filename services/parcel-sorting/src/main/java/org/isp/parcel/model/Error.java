package org.isp.parcel.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Parcel implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String sender;
    private String recipient;
    private String postalCode;
    private SizeEnum size;
    private Float weight;
    private UrgencyEnum urgency;
    private StatusEnum status;

    public enum SizeEnum {
        SMALL, MEDIUM, LARGE
    }

    public enum UrgencyEnum {
        LOW, MEDIUM, HIGH
    }

    public enum StatusEnum {
        REGISTERED, SORTED, DELIVERED
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setStatus(StatusEnum status) {
        this.status = status;
    }
}
