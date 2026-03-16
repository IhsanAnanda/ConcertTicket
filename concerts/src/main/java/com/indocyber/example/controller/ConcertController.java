package com.indocyber.example.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.indocyber.example.dto.GetConcertDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import static org.springframework.http.ResponseEntity.ok;

@Slf4j
@RestController
@RequestMapping("/api/v1")
public class ConcertController {
    @GetMapping("/concerts")
    public ResponseEntity<?> getConcert(
            @RequestBody GetConcertDTO.Request request
    ) throws ExecutionException, InterruptedException, TimeoutException, JsonProcessingException {
        log.info("Request Masuk : "  + request.toString());
        return ResponseEntity.ok().body(GetConcertDTO.Response.builder().error(false).message("OK Dulu").build());
    }
}
