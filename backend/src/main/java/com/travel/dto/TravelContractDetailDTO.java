package com.travel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TravelContractDetailDTO {
    private Long id;
    private String travelDate;
    private String itineraryInfo;
    private String accommodationArea;
}
