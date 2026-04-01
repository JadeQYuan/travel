package com.travel.controller.v1;

import com.travel.dto.PageResult;
import com.travel.dto.TravelContractDTO;
import com.travel.dto.TravelContractVerificationDTO;
import com.travel.dto.TravelContractSignatureDTO;
import com.travel.service.TravelContractService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/travel-contracts")
public class TravelContractController {
    
    @Autowired
    private TravelContractService travelContractService;
    
    @GetMapping
    public List<TravelContractDTO> getAllTravelContracts() {
        return travelContractService.getAllTravelContracts();
    }

    @GetMapping("/page")
    public PageResult<TravelContractDTO> getTravelContractsByPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return travelContractService.getTravelContractsByPage(page, size);
    }
    
    @GetMapping("/{id}")
    public TravelContractDTO getTravelContractById(@PathVariable Long id) {
        return travelContractService.getTravelContractById(id);
    }

    @GetMapping("/s/{code}")
    public TravelContractDTO getTravelContractByCode(@PathVariable String code) {
        return travelContractService.getTravelContractByCode(code);
    }
    
    @PostMapping("/verify")
    public TravelContractDTO verifyContract(@Valid @RequestBody TravelContractVerificationDTO verificationDTO) {
        return travelContractService.verifyContract(verificationDTO);
    }
    
    @PostMapping("/s/{code}/signature")
    public void signContract(@PathVariable String code, @Valid @RequestBody TravelContractSignatureDTO signatureDTO) {
        travelContractService.signContract(code, signatureDTO);
    }
    
    @PostMapping
    public void createTravelContract(@Valid @RequestBody TravelContractDTO travelContractDTO) {
        travelContractService.createTravelContract(travelContractDTO);
    }
    
    @PutMapping("/{id}")
    public void updateTravelContract(@PathVariable Long id, @Valid @RequestBody TravelContractDTO travelContractDTO) {
        travelContractService.updateTravelContract(id, travelContractDTO);
    }
    
    @DeleteMapping("/{id}")
    public void deleteTravelContract(@PathVariable Long id) {
        travelContractService.deleteTravelContract(id);
    }
}
