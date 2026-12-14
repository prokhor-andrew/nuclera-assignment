package com.nuclera.backend.experiment;

import java.util.List;

import org.springframework.stereotype.Service;

import com.nuclera.backend.experiment.domain.SequenceAnalysis;
import com.nuclera.backend.experiment.domain.SequenceDesign;

@Service
public class ExperimentService {

	private final ExperimentRepository repository;

	public ExperimentService(ExperimentRepository repository) {
		this.repository = repository;
	}

	/** Checks the sequences without storing anything. */
	public SequenceAnalysis validate(List<String> sequences) {
		return SequenceDesign.analyze(normalize(sequences));
	}

	/** Stores the experiment, or throws if its sequences break a design rule. */
	public Experiment create(String name, List<String> sequences) {
		List<String> normalized = normalize(sequences);
		SequenceAnalysis analysis = SequenceDesign.analyze(normalized);
		if (!analysis.accepted()) {
			throw new SequenceDesignRejectedException(analysis);
		}
		return repository.create(name.strip(), normalized);
	}

	public CursorPage<Experiment> list(Long cursor, int limit) {
		return repository.findPage(cursor, limit);
	}

	public Experiment get(long id) {
		return repository.findById(id).orElseThrow(() -> new ExperimentNotFoundException(id));
	}

	public void delete(long id) {
		if (!repository.deleteById(id)) {
			throw new ExperimentNotFoundException(id);
		}
	}

	private static List<String> normalize(List<String> sequences) {
		return sequences.stream().map(SequenceDesign::normalize).toList();
	}
}
