package com.indocyber.example.repositories;

import com.indocyber.example.entity.Concert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConcertRepositories extends JpaRepository<Concert, Long> {
}
