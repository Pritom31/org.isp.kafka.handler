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
public class SortCriteria implements Serializable {
    private static final long serialVersionUID = 1L;

    private String postalCode;
    private String size;
    private Float weight;
    private String urgency;
}
