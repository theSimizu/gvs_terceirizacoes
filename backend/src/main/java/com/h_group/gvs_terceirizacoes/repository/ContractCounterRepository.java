package com.h_group.gvs_terceirizacoes.repository;
import com.h_group.gvs_terceirizacoes.entity.ContractCounter;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import java.util.Optional;

public interface ContractCounterRepository extends JpaRepository<ContractCounter,Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from ContractCounter c where c.id = 1")
    Optional<ContractCounter> lockCounter();
}
