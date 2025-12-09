package com.travel.mapper;

import com.travel.entity.Itinerary;
import com.travel.entity.ItineraryDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ItineraryMapper {

    List<Itinerary> findAllWithDetails();

    Itinerary findByIdWithDetails(@Param("id") Long id);

    Itinerary findByCodeWithDetails(@Param("code") String code);

    int insertItinerary(Itinerary itinerary);

    int updateItinerary(Itinerary itinerary);

    int deleteItinerary(@Param("id") Long id);

    int deleteDetailsByItineraryId(@Param("itineraryId") Long itineraryId);

    int insertDetail(ItineraryDetail detail);
}

