package com.h_group.gvs_terceirizacoes_desktop.ui;

import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javafx.application.Platform;
import javafx.concurrent.Task;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class FxAsyncLatestTest {
	@BeforeAll static void toolkit() throws Exception {
		CountDownLatch ready=new CountDownLatch(1);
		try { Platform.startup(ready::countDown); } catch(IllegalStateException started) { ready.countDown(); }
		assertTrue(ready.await(15,TimeUnit.SECONDS));
	}
	@Test void returningToProfilesRestoresControlsEvenIfPreviousOperationFinishedAfterLeaving() throws Exception {
		var service=org.mockito.Mockito.mock(com.h_group.gvs_terceirizacoes_desktop.service.UserService.class);
		org.mockito.Mockito.when(service.findAll()).thenReturn(java.util.List.of());
		CountDownLatch restored=new CountDownLatch(1);
		FutureTask<Void> start=new FutureTask<>(()->{
			UsersPage page=new UsersPage(org.mockito.Mockito.mock(AppShell.class),service);
			javafx.scene.layout.VBox content=(javafx.scene.layout.VBox)page.build();
			content.setDisable(true);
			content.disableProperty().addListener((o,a,b)->{if(!b)restored.countDown();});
			page.onShow(); return null;
		});
		Platform.runLater(start); start.get(10,TimeUnit.SECONDS);
		assertTrue(restored.await(10,TimeUnit.SECONDS));
	}

	@Test void slowEarlierResponseCannotReplaceNewerResponse() throws Exception {
		Object page=new Object(); CountDownLatch started=new CountDownLatch(1),release=new CountDownLatch(1);
		AtomicReference<String> displayed=new AtomicReference<>();
		Task<String> first=FxAsync.runLatest(page,()-> {started.countDown(); await(release); return "antigo";},displayed::set,error->fail(error));
		assertTrue(started.await(10,TimeUnit.SECONDS));
		try {
			Task<String> second=FxAsync.runLatest(page,()->"recente",displayed::set,error->fail(error));
			second.get(10,TimeUnit.SECONDS); flush();
			assertEquals("recente",displayed.get());
		} finally {release.countDown();}
		first.get(10,TimeUnit.SECONDS); flush();
		assertEquals("recente",displayed.get());
	}
	@Test void leavingPageSuppressesStaleCallbacksButDoesNotCancelTheWrite() throws Exception {
		Object page=new Object(); CountDownLatch started=new CountDownLatch(1),release=new CountDownLatch(1);
		AtomicBoolean written=new AtomicBoolean(),updatedOldPage=new AtomicBoolean();
		Task<Boolean> task=FxAsync.runLatest(page,()-> {started.countDown(); await(release); written.set(true); return true;},result->updatedOldPage.set(true),error->updatedOldPage.set(true));
		assertTrue(started.await(10,TimeUnit.SECONDS)); FxAsync.invalidate(page); release.countDown();
		task.get(10,TimeUnit.SECONDS); flush();
		assertTrue(written.get()); assertFalse(updatedOldPage.get());
	}
	private static void await(CountDownLatch latch) { try {if(!latch.await(10,TimeUnit.SECONDS))throw new AssertionError("Timeout");} catch(InterruptedException e){Thread.currentThread().interrupt();throw new RuntimeException(e);} }
	private static void flush() throws Exception {FutureTask<Void> barrier=new FutureTask<>(()->null);Platform.runLater(barrier);barrier.get(10,TimeUnit.SECONDS);}
}
