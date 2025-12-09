package com.travel.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Itinerary {
    private Long id;
    private String customerName;
    private String contactPhone;
    private Integer travelPersonCount;
    private String travelDate;
    private String importantNotes;
    private String code;
    private List<ItineraryDetail> details = new ArrayList<>();
}

