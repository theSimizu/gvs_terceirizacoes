package com.h_group.gvs_terceirizacoes_desktop.ui;

import com.h_group.gvs_terceirizacoes_desktop.dto.ClientDTO;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ClientCardTest {
	@BeforeAll
	static void toolkit() throws Exception {
		CountDownLatch ready = new CountDownLatch(1);
		try { Platform.startup(ready::countDown); } catch (IllegalStateException started) { ready.countDown(); }
		assertTrue(ready.await(15, TimeUnit.SECONDS));
	}

	@Test
	void userCanOpenContactWithoutAdministrativeActions() throws Exception {
		onFx(() -> {
			AtomicReference<String> destination = new AtomicReference<>();
			var card = ClientCard.create(client("12345678909", "11912345678"), false, () -> fail(), () -> fail(), () -> fail(), destination::set);
			assertTrue(labels(card).contains("PESSOA FÍSICA"));
			assertTrue(labels(card).contains("CPF  123.456.789-09"));
			assertTrue(card.getChildren().stream().noneMatch(node -> node instanceof javafx.scene.layout.FlowPane));
			Hyperlink link = (Hyperlink) card.getChildren().stream().filter(Hyperlink.class::isInstance).findFirst().orElseThrow();
			link.fire();
			assertEquals("11912345678", destination.get());
		});
	}

	@Test
	void adminHasActionsAndInvalidPhoneCannotOpenBrowser() throws Exception {
		onFx(() -> {
			AtomicReference<String> action = new AtomicReference<>();
			var card = ClientCard.create(client("12345678000190", "123"), true, () -> action.set("edit"), () -> action.set("toggle"), () -> action.set("delete"), phone -> fail());
			var actions = (javafx.scene.layout.FlowPane) card.getChildren().getLast();
			assertEquals(3, actions.getChildren().size());
			((Button) actions.getChildren().getFirst()).fire();
			assertEquals("edit", action.get());
			Hyperlink link = (Hyperlink) card.getChildren().stream().filter(Hyperlink.class::isInstance).findFirst().orElseThrow();
			assertTrue(link.isDisabled());
		});
	}

	private String labels(Parent parent) {
		StringBuilder text = new StringBuilder();
		for (var node : parent.getChildrenUnmodifiable()) {
			if (node instanceof Label label) { text.append(label.getText()).append('\n'); }
			if (node instanceof Parent child) { text.append(labels(child)); }
		}
		return text.toString();
	}

	private ClientDTO client(String document, String phone) { return new ClientDTO(UUID.randomUUID(), "Pessoa de Teste", document, "teste@example.com", phone, null, "active"); }
	private void onFx(Runnable action) throws Exception { FutureTask<Void> task = new FutureTask<>(() -> { action.run(); return null; }); Platform.runLater(task); task.get(20, TimeUnit.SECONDS); }
}
