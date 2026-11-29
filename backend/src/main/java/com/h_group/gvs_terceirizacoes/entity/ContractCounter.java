package com.h_group.gvs_terceirizacoes.entity;
import jakarta.persistence.*;
import lombok.*;

/** Contador persistente; o bloqueio da linha serializa a emissão entre estações. */
@Entity @Table(name="contract_counter") @Getter @Setter @NoArgsConstructor
public class ContractCounter {
    @Id private Integer id;
    @Column(nullable=false) private long nextValue;
}
