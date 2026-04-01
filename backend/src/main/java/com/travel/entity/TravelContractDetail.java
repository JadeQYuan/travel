package com.travel.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TravelContractDetail {
    private Long id;
    private Long contractId;
    private String travelDate;
    private String itineraryInfo;
    private String accommodationArea;
}
