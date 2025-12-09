package com.travel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItineraryDetailDTO {
    private Long id;
    private String travelDate;
    private String itineraryInfo;
    private String accommodationArea;
    private List<String> vouchers; // 图片URL列表
    private String remarks;
}

