package com.indocyber.example.topic;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class ConcertTopic {
    @Value("${kafka.topic.get-concert-req}")
    private String GetConcertReq;

    @Value("${kafka.topic.get-concert-resp}")
    private String GetConcertResp;

    @Value("${kafka.topic.get-concert-id-req}")
    private String GetConcertByIdReq;

    @Value("${kafka.topic.get-concert-id-resp}")
    private String GetConcertByIdResp;

    @Value("${kafka.topic.insert-concert-req}")
    private String InsertConcertReq;

    @Value("${kafka.topic.insert-concert-resp}")
    private String InsertConcertResp;

    @Bean
    public NewTopic GetConcertReq() {
        return new NewTopic(GetConcertReq, 1, (short) 1);
    }

    @Bean
    public NewTopic GetConcertResp() {
        return new NewTopic(GetConcertResp, 1, (short) 1);
    }

    @Bean
    public NewTopic GetConcertByIdReq() {
        return new NewTopic(GetConcertByIdReq, 1, (short) 1);
    }

    @Bean
    public NewTopic GetConcertByIdResp() {
        return new NewTopic(GetConcertByIdResp, 1, (short) 1);
    }

    @Bean
    public NewTopic InsertConcertReq() {
        return new NewTopic(InsertConcertReq, 1, (short) 1);
    }

    @Bean
    public NewTopic InsertConcertResp() {
        return new NewTopic(InsertConcertResp, 1, (short) 1);
    }
}
