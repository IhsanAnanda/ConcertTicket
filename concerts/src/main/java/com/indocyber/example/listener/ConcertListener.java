package com.indocyber.example.listener;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.indocyber.example.dto.GetConcertDTO;
import com.indocyber.example.service.ConcertService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ConcertListener {

    @Autowired
    private ConcertService concertService;

    @KafkaListener(
            topics = "${kafka.topic.get-concert-req}",
            groupId = "${kafka.consumer.group}",
            containerFactory = "getConcertKafkaListenerContainerFactory")
    @SendTo
    public GetConcertDTO.Response getConcert(String message) throws JsonProcessingException {
        GetConcertDTO.Request request = null;
        GetConcertDTO.Response response = new GetConcertDTO.Response();

        try {
            request = new ObjectMapper().readValue(message, GetConcertDTO.Request.class);
            response = concertService.getConcert(request);
        } catch (Throwable ex){
            return GetConcertDTO.Response.builder()
                    .error(true)
                    .message("Parsing error").build();
        }

        return response;
    }

    @KafkaListener(
            topics = "${kafka.topic.get-concert-id-req}",
            groupId = "${kafka.consumer.group}",
            containerFactory = "getConcertByIdKafkaListenerContainerFactory")
    @SendTo
    public GetConcertDTO.Response getConcertId(String message) throws JsonProcessingException {
        GetConcertDTO.Request request = null;
        GetConcertDTO.Response response = new GetConcertDTO.Response();

        try {
            request = new ObjectMapper().readValue(message, GetConcertDTO.Request.class);
            response = concertService.getConcertById(request);
        } catch (Throwable ex){
            return GetConcertDTO.Response.builder()
                    .error(true)
                    .message("Parsing error").build();
        }

        return response;
    }
}
