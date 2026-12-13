package com.nuclera.backend.experiment.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * The sequence design criteria from the exercise.
 *
 * <p>All sequences must share a common prefix and a common postfix of at least
 * {@value #MIN_PREFIX_LENGTH} amino acids, and the part between the longest
 * common prefix and postfix must be more than 1 and less than 10 amino acids long.
 */
public final class SequenceDesign {

	public static final int MIN_PREFIX_LENGTH = 5;
	public static final int MIN_POSTFIX_LENGTH = 5;
	public static final int MIN_MIDDLE_LENGTH = 2;
	public static final int MAX_MIDDLE_LENGTH = 9;

	/** IUPAC one-letter codes: the 20 standard amino acids plus B, Z and X. */
	public static final String AMINO_ACIDS = "ACDEFGHIKLMNPQRSTVWYBZX";

	private SequenceDesign() {
	}

	/** Removes all whitespace and uppercases, so "mkta yia" becomes "MKTAYIA". */
	public static String normalize(String sequence) {
		return sequence.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
	}

	/** Checks already-normalized sequences against every rule and reports all violations. */
	public static SequenceAnalysis analyze(List<String> sequences) {
		List<Violation> violations = new ArrayList<>();
		for (int i = 0; i < sequences.size(); i++) {
			invalidAminoAcids(sequences.get(i), i).ifPresent(violations::add);
		}

		int prefixLength = commonPrefixLength(sequences);
		int postfixLength = commonPostfixLength(sequences, prefixLength);
		String commonPrefix = sequences.isEmpty() ? "" : sequences.getFirst().substring(0, prefixLength);
		String commonPostfix = sequences.isEmpty() ? ""
				: sequences.getFirst().substring(sequences.getFirst().length() - postfixLength);

		if (prefixLength < MIN_PREFIX_LENGTH) {
			violations.add(new Violation(ViolationCode.PREFIX_TOO_SHORT,
					"The longest common prefix is %d amino acids long; it must be at least %d."
							.formatted(prefixLength, MIN_PREFIX_LENGTH),
					null));
		}
		if (postfixLength < MIN_POSTFIX_LENGTH) {
			violations.add(new Violation(ViolationCode.POSTFIX_TOO_SHORT,
					"The longest common postfix is %d amino acids long; it must be at least %d."
							.formatted(postfixLength, MIN_POSTFIX_LENGTH),
					null));
		}

		List<AnalyzedSequence> analyzed = new ArrayList<>();
		for (int i = 0; i < sequences.size(); i++) {
			String sequence = sequences.get(i);
			String middle = sequence.substring(prefixLength, sequence.length() - postfixLength);
			analyzed.add(new AnalyzedSequence(sequence, commonPrefix, middle, commonPostfix));

			if (middle.length() < MIN_MIDDLE_LENGTH) {
				violations.add(new Violation(ViolationCode.MIDDLE_TOO_SHORT,
						"Sequence %d has %d amino acids between the common prefix and postfix; it must have at least %d."
								.formatted(i + 1, middle.length(), MIN_MIDDLE_LENGTH),
						i));
			} else if (middle.length() > MAX_MIDDLE_LENGTH) {
				violations.add(new Violation(ViolationCode.MIDDLE_TOO_LONG,
						"Sequence %d has %d amino acids between the common prefix and postfix; it must have at most %d."
								.formatted(i + 1, middle.length(), MAX_MIDDLE_LENGTH),
						i));
			}
		}

		return new SequenceAnalysis(commonPrefix, commonPostfix, analyzed, violations);
	}

	private static Optional<Violation> invalidAminoAcids(String sequence, int index) {
		Set<Character> invalid = new TreeSet<>();
		for (char c : sequence.toCharArray()) {
			if (AMINO_ACIDS.indexOf(c) < 0) {
				invalid.add(c);
			}
		}
		if (invalid.isEmpty()) {
			return Optional.empty();
		}
		return Optional.of(new Violation(ViolationCode.INVALID_AMINO_ACID,
				"Sequence %d contains %s, which %s.".formatted(
						index + 1,
						String.join(", ", invalid.stream().map(c -> "'" + c + "'").toList()),
						invalid.size() == 1 ? "is not an amino acid code" : "are not amino acid codes"),
				index));
	}

	private static int commonPrefixLength(List<String> sequences) {
		if (sequences.isEmpty()) {
			return 0;
		}
		String first = sequences.getFirst();
		int length = first.length();
		for (String sequence : sequences) {
			length = Math.min(length, sequence.length());
			for (int i = 0; i < length; i++) {
				if (sequence.charAt(i) != first.charAt(i)) {
					length = i;
					break;
				}
			}
		}
		return length;
	}

	/**
	 * The postfix is capped so it never overlaps the prefix: in the shortest
	 * sequence, prefix and postfix together can't be longer than the sequence.
	 */
	private static int commonPostfixLength(List<String> sequences, int prefixLength) {
		if (sequences.isEmpty()) {
			return 0;
		}
		int shortest = sequences.stream().mapToInt(String::length).min().orElse(0);
		String first = sequences.getFirst();
		int length = shortest - prefixLength;
		for (String sequence : sequences) {
			for (int i = 0; i < length; i++) {
				if (sequence.charAt(sequence.length() - 1 - i) != first.charAt(first.length() - 1 - i)) {
					length = i;
					break;
				}
			}
		}
		return length;
	}
}
