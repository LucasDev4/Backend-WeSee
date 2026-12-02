package com.atlas.backend_atlas.repository;

import com.atlas.backend_atlas.entity.FotoPerfil;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface FotoPerfilRepository extends JpaRepository<FotoPerfil, Long> {

    /** Só a data (sem carregar a imagem): usada para responder 304 (foto não mudou) sem ler o blob. */
    @Query("select f.atualizadaEm from FotoPerfil f where f.userId = :userId")
    Optional<LocalDateTime> findAtualizadaEm(@Param("userId") Long userId);
}
