package com.h_group.gvs_terceirizacoes_desktop.service;

import com.h_group.gvs_terceirizacoes_desktop.api.*;
import com.h_group.gvs_terceirizacoes_desktop.dto.ContractDTO;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DashboardAttentionTest {
	@Test void warnsOnlyAboutActiveContractsExpiringFromTodayThroughThirtyDays() {
		var clients=mock(ClientClient.class);
		var providers=mock(ProviderClient.class);
		var contracts=mock(ContractClient.class);
		var orders=mock(ServiceOrderClient.class);
		when(clients.findAll()).thenReturn(List.of());
		when(providers.findAll()).thenReturn(List.of());
		when(orders.findAll()).thenReturn(List.of());
		var today=contract(LocalDate.now(),"active");
		var boundary=contract(LocalDate.now().plusDays(30),"active");
		when(contracts.findAll()).thenReturn(List.of(boundary,contract(LocalDate.now().plusDays(31),"active"),
				contract(LocalDate.now().minusDays(1),"active"),contract(LocalDate.now(),"closed"),contract(null,"active"),today));
		var result=new DashboardService(clients,providers,contracts,orders).loadSummary();
		assertEquals(List.of(today,boundary),result.expiringContracts());
	}
	private ContractDTO contract(LocalDate end,String status) {
		return new ContractDTO(UUID.randomUUID(),null,null,null,null,LocalDate.now().minusDays(30),end,null,status,"00001/2026");
	}
}
