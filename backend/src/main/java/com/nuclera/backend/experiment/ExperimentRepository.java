package com.nuclera.backend.experiment;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

/**
 * Keeps experiments in memory, so they are shared by all users but lost on restart.
 *
 * <p>Ids only ever grow, which makes the id a stable cursor: "give me the
 * experiments older than id N" means the same thing no matter what is created
 * or deleted in the meantime.
 */
@Repository
public class ExperimentRepository {

	private final ConcurrentSkipListMap<Long, Experiment> experiments = new ConcurrentSkipListMap<>();
	private final AtomicLong nextId = new AtomicLong(1);

	public Experiment create(String name, List<String> sequences) {
		Experiment experiment = new Experiment(nextId.getAndIncrement(), name, sequences, Instant.now());
		experiments.put(experiment.id(), experiment);
		return experiment;
	}

	public Optional<Experiment> findById(long id) {
		return Optional.ofNullable(experiments.get(id));
	}

	/** @return true if an experiment with this id existed */
	public boolean deleteById(long id) {
		return experiments.remove(id) != null;
	}

	/**
	 * Newest first. With a cursor, only experiments older than it.
	 */
	public CursorPage<Experiment> findPage(Long cursor, int limit) {
		NavigableMap<Long, Experiment> older = cursor == null ? experiments : experiments.headMap(cursor, false);

		List<Experiment> items = new ArrayList<>(limit + 1);
		for (Experiment experiment : older.descendingMap().values()) {
			items.add(experiment);
			if (items.size() > limit) {
				break;
			}
		}

		if (items.size() <= limit) {
			return new CursorPage<>(items, null);
		}
		List<Experiment> page = items.subList(0, limit);
		return new CursorPage<>(page, page.getLast().id());
	}
}
