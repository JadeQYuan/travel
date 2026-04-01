package com.travel.controller.v1;

import com.travel.dto.ItineraryDTO;
import com.travel.dto.PageResult;
import com.travel.service.ItineraryService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/itineraries")
public class ItineraryController {
    
    @Autowired
    private ItineraryService itineraryService;
    
    @GetMapping
    public List<ItineraryDTO> getAllItineraries() {
        return itineraryService.getAllItineraries();
    }

    @GetMapping("/page")
    public PageResult<ItineraryDTO> getItinerariesByPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return itineraryService.getItinerariesByPage(page, size);
    }
    
    @GetMapping("/{id}")
    public ItineraryDTO getItineraryById(@PathVariable Long id) {
        return itineraryService.getItineraryById(id);
    }

    @GetMapping("/s/{code}")
    public ItineraryDTO getItineraryByCode(@PathVariable String code) {
        return itineraryService.getItineraryByCode(code);
    }
    
    @PostMapping
    public void createItinerary(@Valid @RequestBody ItineraryDTO itineraryDTO) {
        itineraryService.createItinerary(itineraryDTO);
    }
    
    @PutMapping("/{id}")
    public void updateItinerary(@PathVariable Long id, @Valid @RequestBody ItineraryDTO itineraryDTO) {
        itineraryService.updateItinerary(id, itineraryDTO);
    }
    
    @DeleteMapping("/{id}")
    public void deleteItinerary(@PathVariable Long id) {
        itineraryService.deleteItinerary(id);
    }

    @PostMapping("/vouchers/upload")
    public String uploadVoucher(@RequestPart MultipartFile file) {
        return itineraryService.uploadVoucher(file);
    }

    @GetMapping("/vouchers")
    public void getVoucher(String voucher, HttpServletResponse httpServletResponse) throws IOException {
        itineraryService.getVoucherWithBase64(voucher, httpServletResponse);
    }
}

