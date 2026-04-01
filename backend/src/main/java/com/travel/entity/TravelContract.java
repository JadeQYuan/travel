package com.travel.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TravelContract {
    private Long id;
    private String reservedPhone;
    private String partyARepresentative;
    private Integer travelPersonCount;
    private String contactPhone;
    private String email;
    private String travelDate;
    private Integer travelDays;
    private String partyB;
    private BigDecimal totalAmount;
    private String amountInWords;
    private BigDecimal receivedAmount;
    private BigDecimal unpaidAmount;
    private String costIncluded;
    private String costExcluded;
    private String travelNotes;
    private String cancellationPolicy;
    private String code;
    private String signature;
    private String passportImage;
    private String createdAt;
    private List<TravelContractDetail> details = new ArrayList<>();
}
