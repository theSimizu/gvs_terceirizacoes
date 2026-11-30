package com.h_group.gvs_terceirizacoes_desktop.ui;
import com.h_group.gvs_terceirizacoes_desktop.dto.*;
import com.h_group.gvs_terceirizacoes_desktop.service.*;
import com.h_group.gvs_terceirizacoes_desktop.session.AuthSession;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import javafx.application.Platform;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ShellLayoutTest {
	@TempDir Path temporary;
	@BeforeAll static void toolkit() throws Exception {
		CountDownLatch ready=new CountDownLatch(1);
		try { Platform.startup(ready::countDown); } catch(IllegalStateException started) { ready.countDown(); }
		assertTrue(ready.await(15,TimeUnit.SECONDS));
	}
	@Test void sidebarKeepsNamedLinksAndPutsAppearanceInTheFooter() throws Exception {
		onFx(() -> {
			AuthSession session=new AuthSession(); session.store("test",new UserDTO("test","Pessoa","p@example.com","adm"));
			PageDependencies dependencies=mock(PageDependencies.class);
			DashboardService dashboard=mock(DashboardService.class);
			when(dependencies.dashboardService()).thenReturn(dashboard);
			when(dashboard.loadSummary()).thenReturn(new DashboardSummary(0,0,0,Map.of(),Map.of(),List.of()));
			BorderPane content=(BorderPane)new AppShell(mock(Navigator.class),mock(AuthService.class),session,dependencies).build();
			UiPreferences preferences=new UiPreferences(temporary.resolve("layout.properties"));
			BorderPane frame=(BorderPane)AppearanceControls.wrap(content,null,preferences);
			Scene scene=new Scene(frame,1365,696); styles(scene);
			assertNull(frame.getTop());
			assertNull(content.getTop());
			assertInstanceOf(VBox.class,content.getLeft());
			VBox sidebar=(VBox)content.getLeft();
			for (int[] size : List.of(new int[]{1365,696,90}, new int[]{800,600,200})) {
				preferences.update(settings -> settings.withFont(size[2]));
				frame.resize(size[0],size[1]); frame.applyCss(); frame.layout(); frame.applyCss(); frame.layout();
				assertEquals(size[1], sidebar.getHeight(), 1);
				Node footer=sidebar.getChildren().getLast();
				assertTrue(footer.getBoundsInParent().getMaxY()<=sidebar.getHeight()+1);
				var links = sidebar.lookupAll(".nav-item");
				assertEquals(7, links.size());
				for (Node node : links) {
					Button link = (Button) node;
					assertEquals(ContentDisplay.LEFT, link.getContentDisplay());
					assertFalse(link.getText().isBlank());
					Node label = link.lookup(".text");
					assertInstanceOf(javafx.scene.text.Text.class, label);
					assertEquals(link.getText(), ((javafx.scene.text.Text) label).getText());
					double linkBottom = link.localToScene(link.getLayoutBounds()).getMaxY();
					double footerTop = footer.localToScene(footer.getLayoutBounds()).getMinY();
					assertTrue(linkBottom <= footerTop + 1,
							() -> size[0]+"x"+size[1]+" a "+size[2]+"%: "+link.getText()+" termina em "+linkBottom+", rodapé inicia em "+footerTop);
				}
			}
			Node controls=frame.lookup("#appearance-open"); assertNotNull(controls);
			assertTrue(isDescendant(controls,(Parent)sidebar.getChildren().getLast()));
			assertNotNull(sidebar.lookup(".brand-logo-surface"));
			assertTrue(sidebar.lookupAll(".scroll-pane").isEmpty());
			assertTrue(sidebar.lookupAll(".nav-item").stream().noneMatch(node -> "usuarios".equals(node.getUserData())));
			assertNotNull(sidebar.lookup(".profile-menu"));
		});
	}
	@Test void alternativePaletteChangesPrimaryActionInBothThemes() throws Exception {
		onFx(() -> {
			UiPreferences preferences=new UiPreferences(temporary.resolve("palette.properties"));
			Button action=new Button("Salvar"); action.getStyleClass().add("btn-primary");
			Parent root=AppearanceControls.wrap(new VBox(action),null,preferences);
			Scene scene=new Scene(root,1000,650); styles(scene);
			for(var theme:UiSettings.Theme.values()) {
				preferences.update(v -> new UiSettings(theme,100,false,false,false)); root.applyCss();
				var before=action.getBackground().getFills().getFirst().getFill();
				preferences.update(v -> v.withColors(true)); root.applyCss();
				assertNotEquals(before,action.getBackground().getFills().getFirst().getFill());
			}
		});
	}
	private boolean isDescendant(Node node,Parent ancestor) { for(Node current=node;current!=null;current=current.getParent()) if(current==ancestor)return true; return false; }
	private void styles(Scene scene) { scene.getStylesheets().add(ShellLayoutTest.class.getResource("/css/app.css").toExternalForm()); }
	private void onFx(Runnable action) throws Exception { FutureTask<Void> task=new FutureTask<>(() -> { action.run(); return null; }); Platform.runLater(task); task.get(30,TimeUnit.SECONDS); }
}
