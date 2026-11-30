package com.h_group.gvs_terceirizacoes_desktop.ui;

import java.util.function.Consumer;
import java.util.function.Supplier;
import javafx.concurrent.Task;

/**
 * Executa trabalho em uma Task fora da thread da interface.
 * Os callbacks de sucesso e falha são executados pelo ciclo de eventos JavaFX.
 */
public final class FxAsync {

	private static final java.util.Map<Object,Object> latest = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

	static void invalidate(Object owner) { latest.remove(owner); }

	static <T> Task<T> runLatest(Object owner, Supplier<T> work, Consumer<T> success, Consumer<Throwable> failure) {
		Object ticket = new Object(); latest.put(owner,ticket);
		return start(work, result -> {
			if (latest.remove(owner,ticket)) success.accept(result);
		}, error -> {
			if (latest.remove(owner,ticket)) failure.accept(error);
		});
	}

	private FxAsync() {
	}

	/**
	 * Executa uma operação fora da thread da interface e encaminha seu resultado.
	 * @param <T> tipo do resultado
	 * @param work operação de rede ou processamento
	 * @param onSuccess callback no ciclo JavaFX quando a operação conclui
	 * @param onFailure callback no ciclo JavaFX quando há falha
	 */
	public static <T> void run(Supplier<T> work, Consumer<T> onSuccess, Consumer<Throwable> onFailure) {
		start(work,onSuccess,onFailure);
	}

	private static <T> Task<T> start(Supplier<T> work, Consumer<T> onSuccess, Consumer<Throwable> onFailure) {
		Task<T> task = new Task<>() {
			@Override
			protected T call() {
				return work.get();
			}
		};
		task.setOnSucceeded(event -> onSuccess.accept(task.getValue()));
		task.setOnFailed(event -> onFailure.accept(task.getException()));

		Thread thread = new Thread(task, "fx-request");
		thread.setDaemon(true);
		thread.start();
		return task;
	}

}
