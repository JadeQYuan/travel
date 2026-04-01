package com.travel.service;

import cn.hutool.core.io.FileUtil;
import com.travel.config.AppConfig;
import com.travel.dto.ItineraryDTO;
import com.travel.dto.ItineraryDetailDTO;
import com.travel.dto.PageResult;
import com.travel.entity.Itinerary;
import com.travel.entity.ItineraryDetail;
import com.travel.mapper.ItineraryMapper;
import com.travel.util.PageUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ItineraryService {
    
    @Autowired
    private ItineraryMapper itineraryMapper;

    @Autowired
    private AppConfig appConfig;
    
    public List<ItineraryDTO> getAllItineraries() {
        return itineraryMapper.findAllWithDetails().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public PageResult<ItineraryDTO> getItinerariesByPage(int page, int size) {
        int offset = PageUtil.calculateOffset(page, size);
        return PageUtil.createPageResult(
                () -> itineraryMapper.findWithDetailsByPage(offset, size),
                () -> itineraryMapper.countAll(),
                this::convertToDTO,
                page,
                size
        );
    }
    
    public ItineraryDTO getItineraryById(Long id) {
        Itinerary itinerary = itineraryMapper.findByIdWithDetails(id);
        if (itinerary == null) {
            throw new RuntimeException("行程记录未找到，ID: " + id);
        }
        return convertToDTO(itinerary);
    }

    public ItineraryDTO getItineraryByCode(String code) {
        Itinerary itinerary = itineraryMapper.findByCodeWithDetails(code);
        if (itinerary == null) {
            throw new RuntimeException("行程记录未找到，Code: " + code);
        }
        return convertToDTO(itinerary);
    }
    
    @Transactional
    public void createItinerary(ItineraryDTO itineraryDTO) {
        Itinerary itinerary = convertToEntity(itineraryDTO);
        itinerary.setCode(UUID.randomUUID().toString().replace("-", ""));
        itineraryMapper.insertItinerary(itinerary);

        if (itinerary.getDetails() != null) {
            for (ItineraryDetail detail : itinerary.getDetails()) {
                detail.setItineraryId(itinerary.getId());
                itineraryMapper.insertDetail(detail);
            }
        }
    }
    
    @Transactional
    public void updateItinerary(Long id, ItineraryDTO itineraryDTO) {
        Itinerary itinerary = itineraryMapper.findByIdWithDetails(id);
        if (itinerary == null) {
            throw new RuntimeException("行程记录未找到，ID: " + id);
        }
        
        // 更新基本信息
        itinerary.setCustomerName(itineraryDTO.getCustomerName());
        itinerary.setContactPhone(itineraryDTO.getContactPhone());
        itinerary.setTravelPersonCount(itineraryDTO.getTravelPersonCount());
        itinerary.setTravelDate(itineraryDTO.getTravelDate());
        itinerary.setImportantNotes(itineraryDTO.getImportantNotes());
        
        itineraryMapper.updateItinerary(itinerary);

        // 重建明细
        itineraryMapper.deleteDetailsByItineraryId(itinerary.getId());
        if (itineraryDTO.getDetails() != null) {
            for (ItineraryDetailDTO detailDTO : itineraryDTO.getDetails()) {
                ItineraryDetail detail = convertDetailToEntity(detailDTO);
                detail.setItineraryId(itinerary.getId());
                itineraryMapper.insertDetail(detail);
            }
        }
    }
    
    @Transactional
    public void deleteItinerary(Long id) {
        Itinerary itinerary = itineraryMapper.findByIdWithDetails(id);
        if (itinerary == null) {
            throw new RuntimeException("行程记录未找到，ID: " + id);
        }
        itineraryMapper.deleteDetailsByItineraryId(id);
        itineraryMapper.deleteItinerary(id);
    }
    
    private ItineraryDTO convertToDTO(Itinerary itinerary) {
        ItineraryDTO dto = new ItineraryDTO();
        dto.setId(itinerary.getId());
        dto.setCustomerName(itinerary.getCustomerName());
        dto.setContactPhone(itinerary.getContactPhone());
        dto.setTravelPersonCount(itinerary.getTravelPersonCount());
        dto.setTravelDate(itinerary.getTravelDate());
        dto.setImportantNotes(itinerary.getImportantNotes());
        dto.setCode(itinerary.getCode());
        
        if (itinerary.getDetails() != null) {
            List<ItineraryDetailDTO> detailDTOs = itinerary.getDetails().stream()
                    .map(this::convertDetailToDTO)
                    .collect(Collectors.toList());
//            for (ItineraryDetailDTO detailDTO : detailDTOs) {
//                detailDTO.setVouchers(detailDTO.getVouchers().stream()
//                        .map(this::getVoucherWithBase64).collect(Collectors.toList()));
//            }
            dto.setDetails(detailDTOs);
        }
        
        return dto;
    }
    
    private ItineraryDetailDTO convertDetailToDTO(ItineraryDetail detail) {
        ItineraryDetailDTO dto = new ItineraryDetailDTO();
        dto.setId(detail.getId());
        dto.setTravelDate(detail.getTravelDate());
        dto.setItineraryInfo(detail.getItineraryInfo());
        dto.setAccommodationArea(detail.getAccommodationArea());
        dto.setRemarks(detail.getRemarks());
        
        // 将逗号分隔的URL字符串转换为列表
        if (detail.getVouchers() != null && !detail.getVouchers().isEmpty()) {
            List<String> urls = List.of(detail.getVouchers().split(","));
            dto.setVouchers(urls);
        } else {
            dto.setVouchers(new ArrayList<>());
        }
        
        return dto;
    }
    
    private Itinerary convertToEntity(ItineraryDTO dto) {
        Itinerary itinerary = new Itinerary();
        itinerary.setCustomerName(dto.getCustomerName());
        itinerary.setContactPhone(dto.getContactPhone());
        itinerary.setTravelPersonCount(dto.getTravelPersonCount());
        itinerary.setTravelDate(dto.getTravelDate());
        itinerary.setImportantNotes(dto.getImportantNotes());
        
        if (dto.getDetails() != null) {
            for (ItineraryDetailDTO detailDTO : dto.getDetails()) {
                ItineraryDetail detail = convertDetailToEntity(detailDTO);
                itinerary.getDetails().add(detail);
            }
        }
        
        return itinerary;
    }
    
    private ItineraryDetail convertDetailToEntity(ItineraryDetailDTO dto) {
        ItineraryDetail detail = new ItineraryDetail();
        detail.setTravelDate(dto.getTravelDate());
        detail.setItineraryInfo(dto.getItineraryInfo());
        detail.setAccommodationArea(dto.getAccommodationArea());
        detail.setRemarks(dto.getRemarks());
        
        // 将URL列表转换为逗号分隔的字符串
        if (dto.getVouchers() != null && !dto.getVouchers().isEmpty()) {
            String urls = String.join(",", dto.getVouchers());
            detail.setVouchers(urls);
        } else {
            detail.setVouchers("");
        }
        
        return detail;
    }

    public String uploadVoucher(MultipartFile file) {
        try {
            // 创建上传目录
            Path uploadPath = Paths.get(appConfig.getStorage());
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                throw new RuntimeException("只支持图片文件");
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : "";
            String filename = LocalDate.now() + "/" + UUID.randomUUID() + extension;

            // 保存文件
            Path filePath = uploadPath.resolve(filename);
            File newFile = new File(filePath.toAbsolutePath().toString());
            if (!newFile.getParentFile().exists()) {
                newFile.getParentFile().mkdirs();
            }
            file.transferTo(newFile);
            return filename;
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }

    public void getVoucherWithBase64(String filename, HttpServletResponse httpServletResponse) throws IOException {
        // 构建文件路径
        Path filePath = Paths.get(appConfig.getStorage() + filename);
        File file = filePath.toFile();

//        // 确定文件的MIME类型
//        String contentType = Files.probeContentType(filePath);
//        if (contentType == null) {
//            contentType = "application/octet-stream";
//        }

        // 创建资源对象
        Resource resource = new FileSystemResource(file);

        // 设置响应头
        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.parseMediaType(contentType));
        headers.setContentLength(file.length());
        headers.setContentDispositionFormData("attachment", filename);
        httpServletResponse.setHeader("ContentDisposition", "attachment;" + filename);
        httpServletResponse.getOutputStream().write(FileUtil.readBytes(file));
//        return "data:image/png;base64," + Base64.getEncoder().encodeToString(FileUtil.readBytes(file));
    }
}

