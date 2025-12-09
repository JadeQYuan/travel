package com.travel.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItineraryDetail {
    private Long id;
    private Long itineraryId;
    private String travelDate;
    private String itineraryInfo;
    private String accommodationArea;
    private String vouchers; // 逗号分隔的图片URL
    private String remarks;
}

