package com.indocyber.example.service.impl;

import com.indocyber.example.dto.GetConcertDTO;
import com.indocyber.example.dto.InsertConcertDTO;
import com.indocyber.example.entity.Concert;
import com.indocyber.example.repositories.ConcertRepositories;
import com.indocyber.example.service.ConcertService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class ConcertServiceImpl implements ConcertService {

    @Autowired
    ConcertRepositories concertRepositories;

    @Override
//    @Cacheable(value = "concerts")
    public GetConcertDTO.Response getConcert(GetConcertDTO.Request request) {
        List<GetConcertDTO.DataResp> concertList = concertRepositories.findAll()
                .stream()
                .map(concert -> GetConcertDTO.DataResp.builder()
                        .id(concert.getId())
                        .name(concert.getName())
                        .artist(concert.getArtist())
                        .venue(concert.getVenue())
                        .startTime(concert.getStartTime())
                        .endTime(concert.getEndTime())
                        .totalCapacity(concert.getTotalCapacity())
                        .status(concert.getStatus())
                        .basePrice(concert.getBasePrice())
                        .createdAt(concert.getCreatedAt())
                        .updatedAt(concert.getUpdatedAt())
                        .build())
                .toList();
        log.info("DB Result : \n" + concertList.toString());
        return GetConcertDTO.Response.builder()
                .error(false)
                .listResult(
                        concertList
                ).build();
    }

    @Override
    public GetConcertDTO.Response getConcertById(GetConcertDTO.Request request) {
        Optional<Concert> dbResult =concertRepositories.findById(request.getId());
        if(dbResult.isEmpty()){
            return GetConcertDTO.Response.builder()
                    .error(true)
                    .message("No data found").build();
        }
        return GetConcertDTO.Response.builder()
                .result(GetConcertDTO.DataResp.builder()
                        .id(dbResult.get().getId())
                        .artist(dbResult.get().getArtist())
                        .basePrice(dbResult.get().getBasePrice())
                        .createdAt(dbResult.get().getCreatedAt())
                        .endTime(dbResult.get().getEndTime())
                        .startTime(dbResult.get().getStartTime())
                        .totalCapacity(dbResult.get().getTotalCapacity())
                        .name(dbResult.get().getName())
                        .updatedAt(dbResult.get().getUpdatedAt())
                        .status(dbResult.get().getStatus())
                        .venue(dbResult.get().getVenue())
                        .totalCapacity(dbResult.get().getTotalCapacity())
                        .build())
                .build();
    }

    @Override
    public InsertConcertDTO.Response insertConcert(InsertConcertDTO.Request request) {
        return null;
    }
}
