package com.h_group.gvs_terceirizacoes.repository;

import com.h_group.gvs_terceirizacoes.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ClientRepository extends JpaRepository<Client, UUID> {

    @Query("""
            select (count(c) > 0) from Client c
            where replace(replace(replace(replace(c.cnpj, '.', ''), '/', ''), '-', ''), ' ', '') = :document
              and (:excludedId is null or c.id <> :excludedId)
            """)
    boolean existsByDocument(@Param("document") String document, @Param("excludedId") UUID excludedId);

    Optional<Client> findByCnpj(String cnpj);

    boolean existsByCnpj(String cnpj);

    boolean existsByCnpjAndIdNot(String cnpj, UUID id);
}
