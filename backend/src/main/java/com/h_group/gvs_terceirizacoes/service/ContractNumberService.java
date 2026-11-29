package com.h_group.gvs_terceirizacoes.service;
import com.h_group.gvs_terceirizacoes.entity.ContractCounter;
import com.h_group.gvs_terceirizacoes.repository.ContractCounterRepository;
import com.h_group.gvs_terceirizacoes.repository.ContractRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Locale;

/** Emite sequência global crescente/ano de emissão; números excluídos não são reutilizados. */
@Service
public class ContractNumberService implements ApplicationRunner {
    private final ContractCounterRepository counters;
    private final ContractRepository contracts;
    public ContractNumberService(ContractCounterRepository counters, ContractRepository contracts) {
        this.counters=counters; this.contracts=contracts;
    }
    @Override @Transactional
    public void run(ApplicationArguments args) {
        if (!counters.existsById(1)) {
            ContractCounter counter=new ContractCounter(); counter.setId(1); counter.setNextValue(1);
            counters.saveAndFlush(counter);
        }
        var counter=counters.lockCounter().orElseThrow();
        var existing=contracts.findAll();
        long highest=existing.stream().filter(c -> c.getNumber()!=null)
                .mapToLong(c -> Long.parseLong(c.getNumber().split("/")[0])).max().orElse(0);
        counter.setNextValue(Math.max(counter.getNextValue(), highest+1));
        existing.stream().filter(c -> c.getNumber()==null)
                .sorted(Comparator.comparing(c -> c.getId().toString()))
                .forEach(c -> c.setNumber(allocate(counter)));
    }
    @Transactional
    public String next() { return allocate(counters.lockCounter().orElseThrow()); }
    private String allocate(ContractCounter counter) {
        long value=counter.getNextValue(); counter.setNextValue(value+1);
        return String.format(Locale.ROOT,"%05d/%d",value,LocalDate.now().getYear());
    }
}
