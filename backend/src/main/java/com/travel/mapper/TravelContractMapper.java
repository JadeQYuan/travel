package com.travel.mapper;

import com.travel.entity.TravelContract;
import com.travel.entity.TravelContractDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TravelContractMapper {

    List<TravelContract> findAllWithDetails();

    List<TravelContract> findWithDetailsByPage(@Param("offset") int offset, @Param("limit") int limit);

    long countAll();

    TravelContract findByIdWithDetails(@Param("id") Long id);

    TravelContract findByCodeWithDetails(@Param("code") String code);

    int insertTravelContract(TravelContract travelContract);

    int updateTravelContract(TravelContract travelContract);

    int deleteTravelContract(@Param("id") Long id);

    int deleteDetailsByContractId(@Param("contractId") Long contractId);

    int insertDetail(TravelContractDetail detail);
}
