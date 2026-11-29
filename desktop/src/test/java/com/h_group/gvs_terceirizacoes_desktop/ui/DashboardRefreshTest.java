package com.h_group.gvs_terceirizacoes_desktop.ui;
import com.h_group.gvs_terceirizacoes_desktop.dto.DashboardSummary;
import java.util.*;
import java.util.concurrent.*;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Node;
import javafx.scene.chart.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class DashboardRefreshTest {
	@BeforeAll static void toolkit() throws Exception {
		CountDownLatch ready=new CountDownLatch(1);
		try { Platform.startup(ready::countDown); } catch(IllegalStateException started) { ready.countDown(); }
		assertTrue(ready.await(15,TimeUnit.SECONDS));
	}
	@Test void emptyRefreshNeverExpandsScaleAndPopulatedRefreshKeepsStatusColors() throws Exception {
		FutureTask<Void> task=new FutureTask<>(() -> {
			DashboardPage page=new DashboardPage(null,null);
			Parent root=(Parent)page.build();
			for(int i=0;i<20;i++) page.applySummary(new DashboardSummary(0,0,0,Map.of(),Map.of(),List.of()));
			BarChart<?,?> bars=find(root,BarChart.class);
			NumberAxis axis=(NumberAxis)bars.getYAxis();
			assertEquals(0,axis.getLowerBound()); assertEquals(1,axis.getUpperBound());
			assertFalse(bars.getAnimated());
			for(int i=0;i<5;i++) page.applySummary(new DashboardSummary(1,2,1,Map.of("completed",2L),Map.of("Limpeza",2L),List.of()));
			assertEquals(2,axis.getUpperBound());
			PieChart pie=find(root,PieChart.class);
			assertFalse(pie.getAnimated()); assertEquals(1,pie.getData().size());
			assertTrue(pie.getData().getFirst().getNode().getStyleClass().contains("order-completed"));
			return null;
		});
		Platform.runLater(task); task.get(20,TimeUnit.SECONDS);
	}
	private <T> T find(Parent root,Class<T> type) {
		for(Node child:root.getChildrenUnmodifiable()) {
			if(type.isInstance(child)) return type.cast(child);
			if(child instanceof Parent parent) { T found=find(parent,type); if(found!=null) return found; }
		}
		return null;
	}
}
