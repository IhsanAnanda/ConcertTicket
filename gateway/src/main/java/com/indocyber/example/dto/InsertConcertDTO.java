package com.indocyber.example.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class InsertConcertDTO {
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request{
        private String name;
        private String artist;
        private String venue;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private Integer totalCapacity;
        private String status;
        private BigDecimal basePrice;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response{
        private Boolean error;
        private String message;
        private GetConcertDTO.DataResp result;
        private List<GetConcertDTO.DataResp> listResult;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class DataResp{
        private Long id;
        private String name;
        private String artist;
        private String venue;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private Integer totalCapacity;
        private String status;
        private BigDecimal basePrice;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
