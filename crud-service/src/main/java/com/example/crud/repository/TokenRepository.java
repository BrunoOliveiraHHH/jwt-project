package com.example.crud.repository;

import com.example.crud.entity.Token;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TokenRepository extends JpaRepository<Token, Long> {
    List<Token> findByUsuarioId(Long usuarioId);
}
