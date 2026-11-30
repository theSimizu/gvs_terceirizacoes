package com.h_group.gvs_terceirizacoes_desktop.ui;

import com.h_group.gvs_terceirizacoes_desktop.dto.ClientDTO;
import com.h_group.gvs_terceirizacoes_desktop.dto.DashboardSummary;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.scene.*;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.skin.DatePickerSkin;
import javafx.scene.layout.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class ResponsiveUiTest {
	@BeforeAll static void toolkit() throws Exception {
		CountDownLatch ready=new CountDownLatch(1);
		try { Platform.startup(ready::countDown); } catch(IllegalStateException started) { ready.countDown(); }
		assertTrue(ready.await(15,TimeUnit.SECONDS));
	}

	@Test void narrowListingRetainsFieldsAndActionsAndWideListingFitsWithoutInnerScroll() throws Exception {
		onFx(() -> {
			TableView<String> table=new TableView<>(FXCollections.observableArrayList("Marina Duarte","Rafael Monteiro"));
			TableColumn<String,String> column=new TableColumn<>("Profissional");
			column.setCellValueFactory(row -> new ReadOnlyStringWrapper(row.getValue())); column.setMinWidth(560); column.setPrefWidth(900);
			table.getColumns().add(column);
			StackPane root=ResponsiveTable.wrap(table,item -> new Button("Editar "+item));
			Scene scene=new Scene(root,480,600); styles(scene); layout(root,480,600);
			assertFalse(table.isManaged());
			assertTrue(text(root).contains("Marina Duarte"));
			assertTrue(text(root).contains("Profissional"));
			assertEquals(2,root.lookupAll(".responsive-record").size());
			table.setDisable(true);
			assertTrue(root.lookupAll(".responsive-record .button").stream().allMatch(Node::isDisabled));
			table.setDisable(false);
			layout(root,1100,table.prefHeight(1100));
			assertTrue(table.isManaged());
			assertTrue(table.getHeight()>=table.getFixedCellSize()*2);
			assertTrue(table.lookupAll(".scroll-bar").stream().filter(n -> n instanceof ScrollBar)
					.noneMatch(n -> n.isVisible() && n.getBoundsInParent().getWidth()>0 && n.getBoundsInParent().getHeight()>0));
		});
	}

	@Test void choiceSearchHandlesAccentsAndDocumentMasksWithoutSelectingTheWrongAccount() throws Exception {
		onFx(() -> {
			ClientDTO first=new ClientDTO(UUID.randomUUID(),"Clínica Vale Sereno","12345678000190","a@clinica.example","19900000101",null,"active");
			ClientDTO second=new ClientDTO(UUID.randomUUID(),"Vila Serena","23456789000100","b@vila.example","19900000102",null,"active");
			ComboBox<ClientDTO> choice=new ComboBox<>(); choice.setValue(second);
			TextField search=ChoiceSearch.attach(choice,List.of(first,second),c -> c.legalName()+" "+c.cnpj(),"Pesquisar cliente");
			assertEquals(second,choice.getValue());
			search.setText("clinica"); assertEquals(List.of(first),List.copyOf(choice.getItems())); assertNull(choice.getValue());
			search.setText("12.345.678/0001-90"); assertEquals(List.of(first),List.copyOf(choice.getItems()));
			search.clear(); assertEquals(2,choice.getItems().size());
		});
	}

	@Test void typedDateIsCommittedAndImpossibleDateNeverUsesTheOldValueSilently() throws Exception {
		onFx(() -> {
			DatePicker date=new DatePicker(LocalDate.of(2026,11,1)); DateControls.configure(date);
			date.getEditor().setText("15/12/2026");
			assertTrue(DateControls.commit(date,"Data").isEmpty()); assertEquals(LocalDate.of(2026,12,15),date.getValue());
			date.getEditor().setText("31/02/2026");
			assertTrue(DateControls.commit(date,"Data").isPresent()); assertEquals(LocalDate.of(2026,12,15),date.getValue());
			date.getEditor().clear(); assertTrue(DateControls.commit(date,"Data").isEmpty()); assertNull(date.getValue());
		});
	}

	@Test void freeTextIsNotTranslatedAsStatusInCompactRows() throws Exception {
		onFx(() -> {
			TableView<String> table=new TableView<>(FXCollections.observableArrayList("active"));
			TableColumn<String,String> name=new TableColumn<>("Nome"); name.setCellValueFactory(row->new ReadOnlyStringWrapper(row.getValue()));
			table.getColumns().add(name); StackPane root=ResponsiveTable.wrap(table,item->null);
			Scene scene = new Scene(root, 80, 320); styles(scene); layout(root,80,320);
			assertFalse(table.isVisible());
			assertTrue(text(root).contains("active")); assertFalse(text(root).contains("Ativo"));
		});
	}

	@Test void calendarPreservesNativeContentAndTodayWorksAfterSkinReplacement() throws Exception {
		onFx(() -> {
			DatePicker picker=new DatePicker(LocalDate.of(2026,1,1)); DateControls.configure(picker); DateControls.configure(picker);
			assertTrue(((DatePickerSkin)picker.getSkin()).getPopupContent().getClass().getName().endsWith("DatePickerContent"));
			for(int i=0;i<2;i++) {
				Parent popup=(Parent)((DatePickerSkin)picker.getSkin()).getPopupContent();
				new Scene(new StackPane(popup)); popup.applyCss(); popup.layout();
				assertEquals(1,popup.lookupAll("#calendar-today").size());
				((Button)popup.lookup("#calendar-today")).fire(); assertEquals(LocalDate.now(),picker.getValue());
				picker.setSkin(new DatePickerSkin(picker));
			}
			assertEquals("15/12/2026",picker.getConverter().toString(LocalDate.of(2026,12,15)));
		});
	}

	@Test void orderChartUsesWrappingLegendWithoutFloatingLabels() throws Exception {
		onFx(() -> {
			DashboardPage page=new DashboardPage(null,null); Parent root=(Parent)page.build();
			page.applySummary(new DashboardSummary(6,5,6,Map.of("pending",2L,"completed",2L,"canceled",1L,"in_progress",1L),Map.of(),List.of()));
			Scene scene=new Scene(root,460,1800); styles(scene); layout((Region)root,460,1800);
			PieChart pie=find(root,PieChart.class); assertFalse(pie.getLabelsVisible()); assertFalse(pie.isLegendVisible());
			FlowPane legend=(FlowPane)root.lookup(".orders-legend"); assertEquals(4,legend.getChildren().size());
			assertTrue(text(legend).contains("Concluídas (2)"));
			for(Node a:legend.getChildren()) for(Node b:legend.getChildren()) {
				if(a!=b) assertFalse(a.getBoundsInParent().intersects(b.getBoundsInParent()));
			}
		});
	}

	private void styles(Scene scene) { scene.getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm()); UiPreferences.get().attach(scene.getRoot()); }
	private void layout(Region root,double width,double height) { root.resize(width,height); root.applyCss(); root.layout(); root.layout(); }
	private String text(Parent root) { StringBuilder result=new StringBuilder(); for(Node n:root.getChildrenUnmodifiable()) { if(n instanceof Label label) result.append(label.getText()); if(n instanceof Parent p) result.append(text(p)); } return result.toString(); }
	private <T> T find(Parent root,Class<T> type) { for(Node n:root.getChildrenUnmodifiable()) { if(type.isInstance(n))return type.cast(n); if(n instanceof Parent p) { T found=find(p,type); if(found!=null)return found; } } return null; }
	private void onFx(Runnable action) throws Exception { FutureTask<Void> task=new FutureTask<>(() -> { action.run(); return null; }); Platform.runLater(task); task.get(30,TimeUnit.SECONDS); }
}
