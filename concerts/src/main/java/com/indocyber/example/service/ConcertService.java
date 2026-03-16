package com.indocyber.example.service;

import com.indocyber.example.dto.GetConcertDTO;
import com.indocyber.example.dto.InsertConcertDTO;

public interface ConcertService {
    public GetConcertDTO.Response getConcert(GetConcertDTO.Request request);
    public GetConcertDTO.Response getConcertById(GetConcertDTO.Request request);
    public InsertConcertDTO.Response insertConcert(InsertConcertDTO.Request request);
}
