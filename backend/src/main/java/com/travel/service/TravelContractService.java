package com.travel.service;

import com.travel.dto.PageResult;
import com.travel.dto.TravelContractDTO;
import com.travel.dto.TravelContractDetailDTO;
import com.travel.dto.TravelContractVerificationDTO;
import com.travel.dto.TravelContractSignatureDTO;
import com.travel.entity.TravelContract;
import com.travel.entity.TravelContractDetail;
import com.travel.mapper.TravelContractMapper;
import com.travel.util.PageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TravelContractService {
    
    @Autowired
    private TravelContractMapper travelContractMapper;
    
    public List<TravelContractDTO> getAllTravelContracts() {
        return travelContractMapper.findAllWithDetails().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public PageResult<TravelContractDTO> getTravelContractsByPage(int page, int size) {
        int offset = PageUtil.calculateOffset(page, size);
        return PageUtil.createPageResult(
                () -> travelContractMapper.findWithDetailsByPage(offset, size),
                () -> travelContractMapper.countAll(),
                this::convertToDTO,
                page,
                size
        );
    }
    
    public TravelContractDTO getTravelContractById(Long id) {
        TravelContract contract = travelContractMapper.findByIdWithDetails(id);
        if (contract == null) {
            throw new RuntimeException("旅游合同未找到,ID: " + id);
        }
        return convertToDTO(contract);
    }

    public TravelContractDTO getTravelContractByCode(String code) {
        TravelContract contract = travelContractMapper.findByCodeWithDetails(code);
        if (contract == null) {
            throw new RuntimeException("旅游合同未找到,Code: " + code);
        }
        return convertToDTO(contract);
    }
    
    public TravelContractDTO verifyContract(TravelContractVerificationDTO verificationDTO) {
        TravelContract contract = travelContractMapper.findByCodeWithDetails(verificationDTO.getCode());
        if (contract == null) {
            throw new RuntimeException("旅游合同未找到,Code: " + verificationDTO.getCode());
        }
        if (!contract.getReservedPhone().equals(verificationDTO.getReservedPhone())) {
            throw new RuntimeException("预留手机号校验失败");
        }
        return convertToDTO(contract);
    }
    
    @Transactional
    public void signContract(String code, TravelContractSignatureDTO signatureDTO) {
        TravelContract contract = travelContractMapper.findByCodeWithDetails(code);
        if (contract == null) {
            throw new RuntimeException("旅游合同未找到,Code: " + code);
        }
        System.out.println("=== 签署合同 ===");
        System.out.println("合同Code: " + code);
        System.out.println("签名数据: " + (signatureDTO.getSignature() != null ? signatureDTO.getSignature().substring(0, Math.min(50, signatureDTO.getSignature().length())) : "null"));
        System.out.println("护照图片: " + (signatureDTO.getPassportImage() != null ? signatureDTO.getPassportImage().substring(0, Math.min(50, signatureDTO.getPassportImage().length())) : "null"));
        contract.setSignature(signatureDTO.getSignature());
        contract.setPassportImage(signatureDTO.getPassportImage());
        System.out.println("设置签名后: " + contract.getSignature());
        System.out.println("设置护照图片后: " + contract.getPassportImage());
        travelContractMapper.updateTravelContract(contract);
        System.out.println("合同签署完成");
    }
    
    @Transactional
    public void createTravelContract(TravelContractDTO travelContractDTO) {
        TravelContract contract = convertToEntity(travelContractDTO);
        contract.setCode(UUID.randomUUID().toString().replace("-", ""));
        travelContractMapper.insertTravelContract(contract);

        if (contract.getDetails() != null) {
            for (TravelContractDetail detail : contract.getDetails()) {
                detail.setContractId(contract.getId());
                travelContractMapper.insertDetail(detail);
            }
        }
    }
    
    @Transactional
    public void updateTravelContract(Long id, TravelContractDTO travelContractDTO) {
        TravelContract contract = travelContractMapper.findByIdWithDetails(id);
        if (contract == null) {
            throw new RuntimeException("旅游合同未找到,ID: " + id);
        }
        
        contract.setReservedPhone(travelContractDTO.getReservedPhone());
        contract.setPartyARepresentative(travelContractDTO.getPartyARepresentative());
        contract.setTravelPersonCount(travelContractDTO.getTravelPersonCount());
        contract.setContactPhone(travelContractDTO.getContactPhone());
        contract.setEmail(travelContractDTO.getEmail());
        contract.setTravelDate(travelContractDTO.getTravelDate());
        contract.setTravelDays(travelContractDTO.getTravelDays());
        contract.setPartyB(travelContractDTO.getPartyB());
        contract.setTotalAmount(travelContractDTO.getTotalAmount());
        contract.setAmountInWords(travelContractDTO.getAmountInWords());
        contract.setReceivedAmount(travelContractDTO.getReceivedAmount());
        contract.setUnpaidAmount(travelContractDTO.getUnpaidAmount());
        contract.setCostIncluded(travelContractDTO.getCostIncluded());
        contract.setCostExcluded(travelContractDTO.getCostExcluded());
        contract.setTravelNotes(travelContractDTO.getTravelNotes());
        contract.setCancellationPolicy(travelContractDTO.getCancellationPolicy());
        
        travelContractMapper.updateTravelContract(contract);

        travelContractMapper.deleteDetailsByContractId(contract.getId());
        if (travelContractDTO.getDetails() != null) {
            for (TravelContractDetailDTO detailDTO : travelContractDTO.getDetails()) {
                TravelContractDetail detail = convertDetailToEntity(detailDTO);
                detail.setContractId(contract.getId());
                travelContractMapper.insertDetail(detail);
            }
        }
    }
    
    @Transactional
    public void deleteTravelContract(Long id) {
        TravelContract contract = travelContractMapper.findByIdWithDetails(id);
        if (contract == null) {
            throw new RuntimeException("旅游合同未找到,ID: " + id);
        }
        travelContractMapper.deleteDetailsByContractId(id);
        travelContractMapper.deleteTravelContract(id);
    }
    
    private TravelContractDTO convertToDTO(TravelContract contract) {
        TravelContractDTO dto = new TravelContractDTO();
        dto.setId(contract.getId());
        dto.setReservedPhone(contract.getReservedPhone());
        dto.setPartyARepresentative(contract.getPartyARepresentative());
        dto.setTravelPersonCount(contract.getTravelPersonCount());
        dto.setContactPhone(contract.getContactPhone());
        dto.setEmail(contract.getEmail());
        dto.setTravelDate(contract.getTravelDate());
        dto.setTravelDays(contract.getTravelDays());
        dto.setPartyB(contract.getPartyB());
        dto.setTotalAmount(contract.getTotalAmount());
        dto.setAmountInWords(contract.getAmountInWords());
        dto.setReceivedAmount(contract.getReceivedAmount());
        dto.setUnpaidAmount(contract.getUnpaidAmount());
        dto.setCostIncluded(contract.getCostIncluded());
        dto.setCostExcluded(contract.getCostExcluded());
        dto.setTravelNotes(contract.getTravelNotes());
        dto.setCancellationPolicy(contract.getCancellationPolicy());
        dto.setCode(contract.getCode());
        dto.setSignature(contract.getSignature());
        dto.setPassportImage(contract.getPassportImage());
        dto.setCreatedAt(contract.getCreatedAt());
        
        if (contract.getDetails() != null) {
            List<TravelContractDetailDTO> detailDTOs = contract.getDetails().stream()
                    .map(this::convertDetailToDTO)
                    .collect(Collectors.toList());
            dto.setDetails(detailDTOs);
        }
        
        return dto;
    }
    
    private TravelContractDetailDTO convertDetailToDTO(TravelContractDetail detail) {
        TravelContractDetailDTO dto = new TravelContractDetailDTO();
        dto.setId(detail.getId());
        dto.setTravelDate(detail.getTravelDate());
        dto.setItineraryInfo(detail.getItineraryInfo());
        dto.setAccommodationArea(detail.getAccommodationArea());
        return dto;
    }
    
    private TravelContract convertToEntity(TravelContractDTO dto) {
        TravelContract contract = new TravelContract();
        contract.setReservedPhone(dto.getReservedPhone());
        contract.setPartyARepresentative(dto.getPartyARepresentative());
        contract.setTravelPersonCount(dto.getTravelPersonCount());
        contract.setContactPhone(dto.getContactPhone());
        contract.setEmail(dto.getEmail());
        contract.setTravelDate(dto.getTravelDate());
        contract.setTravelDays(dto.getTravelDays());
        contract.setPartyB(dto.getPartyB());
        contract.setTotalAmount(dto.getTotalAmount());
        contract.setAmountInWords(dto.getAmountInWords());
        contract.setReceivedAmount(dto.getReceivedAmount());
        contract.setUnpaidAmount(dto.getUnpaidAmount());
        contract.setCostIncluded(dto.getCostIncluded());
        contract.setCostExcluded(dto.getCostExcluded());
        contract.setTravelNotes(dto.getTravelNotes());
        contract.setCancellationPolicy(dto.getCancellationPolicy());
        
        if (dto.getDetails() != null) {
            for (TravelContractDetailDTO detailDTO : dto.getDetails()) {
                TravelContractDetail detail = convertDetailToEntity(detailDTO);
                contract.getDetails().add(detail);
            }
        }
        
        return contract;
    }
    
    private TravelContractDetail convertDetailToEntity(TravelContractDetailDTO dto) {
        TravelContractDetail detail = new TravelContractDetail();
        detail.setTravelDate(dto.getTravelDate());
        detail.setItineraryInfo(dto.getItineraryInfo());
        detail.setAccommodationArea(dto.getAccommodationArea());
        return detail;
    }
}
