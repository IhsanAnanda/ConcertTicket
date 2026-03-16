package com.indocyber.example.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.indocyber.example.dto.GetConcertDTO;
import com.indocyber.example.dto.InsertConcertDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.kafka.requestreply.RequestReplyFuture;
import org.springframework.web.bind.annotation.*;

import javax.websocket.server.PathParam;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.springframework.http.ResponseEntity.ok;

@Slf4j
@RestController
@RequestMapping("/api/v1")
public class ConcertController {

    @Value(("${kafka.topic.get-concert-req}"))
    private String getConcertTopicRequest;

    @Value(("${kafka.topic.get-concert-id-req}"))
    private String getConcertByIdTopicRequest;

    @Autowired
    private ReplyingKafkaTemplate<String, GetConcertDTO.Request, String> getConcertRequestReplyKafkaTemplate;

    @Autowired
    private ReplyingKafkaTemplate<String, GetConcertDTO.Request, String> getConcertByIdRequestReplyKafkaTemplate;

    @GetMapping("/concerts")
    public ResponseEntity<?> getConcert(
            @RequestBody GetConcertDTO.Request request
    ) throws ExecutionException, InterruptedException, TimeoutException, JsonProcessingException {
        log.info("Request GetConcert Masuk : "  + request.toString());
//        return ResponseEntity.ok().body(GetConcertDTO.Response.builder().error(false).message("OK Dulu").build());

        ProducerRecord<String, GetConcertDTO.Request> pr = new ProducerRecord<>(getConcertTopicRequest, request);
        RequestReplyFuture<String, GetConcertDTO.Request, String> future = getConcertRequestReplyKafkaTemplate.sendAndReceive(pr);
        ConsumerRecord<String, String> record = future.get(5, TimeUnit.MINUTES);
        log.info("Kafka finished");
        return ok().body(new ObjectMapper().readValue(record.value(), Map.class));
    }

    @GetMapping("/concert/{id}")
    public ResponseEntity<?> getConcertById(
            @PathVariable("id") String id
    ) throws ExecutionException, InterruptedException, TimeoutException, JsonProcessingException {
        log.info("Request Masuk : "  + id);
        try{
            GetConcertDTO.Request request = GetConcertDTO.Request.builder().id(Long.valueOf(id)).build();
            ProducerRecord<String, GetConcertDTO.Request> pr = new ProducerRecord<>(getConcertByIdTopicRequest, request);
            RequestReplyFuture<String, GetConcertDTO.Request, String> future = getConcertByIdRequestReplyKafkaTemplate.sendAndReceive(pr);
            ConsumerRecord<String, String> record = future.get(5, TimeUnit.MINUTES);
            return ok().body(new ObjectMapper().readValue(record.value(), Map.class));
        }catch (Exception e){
            return ok().body(GetConcertDTO.Response.builder().error(true).message("Unexpected Error").build());
        }
    }

    @PostMapping("/concerts")
    public ResponseEntity<?> inserConcert(
            @RequestBody InsertConcertDTO.Request request
    ) throws ExecutionException, InterruptedException, TimeoutException, JsonProcessingException {
        log.info("Request Masuk : "  + request.toString());
        return ResponseEntity.ok().body(InsertConcertDTO.Response.builder().error(false).message("OK Dulu").build());
    }
}
