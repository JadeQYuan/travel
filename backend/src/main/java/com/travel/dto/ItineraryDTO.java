package com.travel.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItineraryDTO {
    private Long id;
    
    @NotBlank(message = "客户姓名不能为空")
    private String customerName;
    
    @NotBlank(message = "联系电话不能为空")
    private String contactPhone;
    
    @NotNull(message = "出行人数不能为空")
    @Positive(message = "出行人数必须大于0")
    private Integer travelPersonCount;
    
    @NotBlank(message = "出行日期不能为空")
    private String travelDate;
    
    private String importantNotes;
    
    private String code;
    
    @Valid
    private List<ItineraryDetailDTO> details = new ArrayList<>();
}

