package com.nuclera.backend.experiment;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

class ExperimentRepositoryTest {

	private final ExperimentRepository repository = new ExperimentRepository();

	private void createExperiments(int count) {
		IntStream.rangeClosed(1, count).forEach(i -> repository.create("Experiment " + i, List.of("MKTAYIA")));
	}

	private static List<Long> ids(CursorPage<Experiment> page) {
		return page.items().stream().map(Experiment::id).toList();
	}

	@Test
	void assignsIncreasingIds() {
		Experiment first = repository.create("First", List.of("MKTAYIA"));
		Experiment second = repository.create("Second", List.of("MKTAYIA"));

		assertThat(second.id()).isGreaterThan(first.id());
		assertThat(repository.findById(first.id())).contains(first);
	}

	@Test
	void pagesNewestFirstUntilTheEnd() {
		createExperiments(5);

		CursorPage<Experiment> first = repository.findPage(null, 2);
		CursorPage<Experiment> second = repository.findPage(first.nextCursor(), 2);
		CursorPage<Experiment> third = repository.findPage(second.nextCursor(), 2);

		assertThat(ids(first)).containsExactly(5L, 4L);
		assertThat(ids(second)).containsExactly(3L, 2L);
		assertThat(ids(third)).containsExactly(1L);
		assertThat(third.nextCursor()).isNull();
	}

	@Test
	void hasNoNextCursorWhenTheLastPageIsExactlyFull() {
		createExperiments(4);

		CursorPage<Experiment> first = repository.findPage(null, 2);
		CursorPage<Experiment> second = repository.findPage(first.nextCursor(), 2);

		assertThat(ids(second)).containsExactly(2L, 1L);
		assertThat(second.nextCursor()).isNull();
	}

	@Test
	void cursorStaysStableWhenExperimentsAreCreatedOrDeleted() {
		createExperiments(5);
		CursorPage<Experiment> first = repository.findPage(null, 2);

		repository.create("Newer", List.of("MKTAYIA"));
		repository.deleteById(3);

		assertThat(ids(repository.findPage(first.nextCursor(), 2))).containsExactly(2L, 1L);
	}

	@Test
	void returnsAnEmptyPageWhenThereIsNothing() {
		CursorPage<Experiment> page = repository.findPage(null, 20);

		assertThat(page.items()).isEmpty();
		assertThat(page.nextCursor()).isNull();
	}

	@Test
	void deletesById() {
		Experiment experiment = repository.create("Doomed", List.of("MKTAYIA"));

		assertThat(repository.deleteById(experiment.id())).isTrue();
		assertThat(repository.deleteById(experiment.id())).isFalse();
		assertThat(repository.findById(experiment.id())).isEmpty();
	}
}
