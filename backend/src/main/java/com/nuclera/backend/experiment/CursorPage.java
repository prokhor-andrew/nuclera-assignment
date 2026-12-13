package com.nuclera.backend.experiment;

import java.util.List;
import java.util.function.Function;

/**
 * One page of results, newest first.
 *
 * @param nextCursor pass this as {@code cursor} to get the next page; null on the last page
 */
public record CursorPage<T>(
		List<T> items,
		Long nextCursor) {

	public CursorPage {
		items = List.copyOf(items);
	}

	public <R> CursorPage<R> map(Function<T, R> mapper) {
		return new CursorPage<>(items.stream().map(mapper).toList(), nextCursor);
	}
}
