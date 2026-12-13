package com.nuclera.backend.experiment.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SequenceDesignTest {

	/** The accepted example set from the exercise. */
	static final List<String> ACCEPTED_EXAMPLE = List.of(
			"MKTAYIAVRNDQGSKLEA", "MKTAYIAFPTLWGSKLEA", "MKTAYIACIMHYGSKLEA", "MKTAYIADNRQEPGSKLEA",
			"MKTAYIATWFGVLGSKLEA", "MKTAYIAYHCKIMGSKLEA", "MKTAYIASAPLTNGSKLEA", "MKTAYIAQVGDRFEGSKLEA",
			"MKTAYIAWMYNPITGSKLEA", "MKTAYIALKHCSAVGSKLEA", "MKTAYIAEDRTQGNGSKLEA", "MKTAYIAGHSTAVCGSKLEA",
			"MKTAYIAFVIYPWMLGSKLEA", "MKTAYIANQTSRHKDGSKLEA", "MKTAYIAAGCLEVPTGSKLEA", "MKTAYIAMWYFQNRIGSKLEA",
			"MKTAYIADEKRHSTNQGSKLEA", "MKTAYIAVLIMFWYPGGSKLEA", "MKTAYIACASTNQGHRGSKLEA", "MKTAYIAPWIFYEDKVGSKLEA");

	/** The rejected example set from the exercise. */
	static final List<String> REJECTED_EXAMPLE = List.of(
			"MAEGQLFSHRTPVNDK", "MAEGWYCITRTPVNDK", "MAEGDNRGVRTPVNDK", "MAEGKMPAERTPVNDK",
			"MAEGGTSLWYRTPVNDK", "MAEGHCFVIMRTPVNDK", "MAEGNEQDKRRTPVNDK", "MAEGPAVTGSRTPVNDK",
			"MAEGYWMFILVRTPVNDK", "MAEGSQNTHGARTPVNDK", "MAEGEDKRPCVRTPVNDK", "MAEGIMYFWNTRTPVNDK",
			"MAEGAVLGSTPCRTPVNDK", "MAEGRKHDENQYRTPVNDK", "MAEGFWMIVLTSRTPVNDK", "MAEGNQGPAHCERTPVNDK",
			"MAEGKRDEHNQSTRTPVNDK", "MAEGMFWYVILPARTPVNDK", "MAEGCGTSNAQHRRTPVNDK", "MAEGVIDEKWGSYPFRTPVNDK");

	/** 20 sequences "PPPPP" + middle + "QQQQQ", each with a different first middle letter. */
	static List<String> withMiddleLength(int middleLength) {
		String letters = "ACDEFGHIKLMNRSTVWYBZ";
		return IntStream.range(0, 20)
				.mapToObj(i -> "PPPPP" + letters.charAt(i) + "A".repeat(Math.max(0, middleLength - 2))
						+ (middleLength >= 2 ? String.valueOf(letters.charAt(19 - i)) : "") + "QQQQQ")
				.toList();
	}

	static List<ViolationCode> codes(SequenceAnalysis analysis) {
		return analysis.violations().stream().map(Violation::code).toList();
	}

	@Nested
	class ExerciseExamples {

		@Test
		void acceptsTheAcceptedExample() {
			SequenceAnalysis analysis = SequenceDesign.analyze(ACCEPTED_EXAMPLE);

			assertThat(analysis.accepted()).isTrue();
			assertThat(analysis.commonPrefix()).isEqualTo("MKTAYIA");
			assertThat(analysis.commonPostfix()).isEqualTo("GSKLEA");
			assertThat(analysis.sequences().getFirst().middle()).isEqualTo("VRNDQ");
			assertThat(analysis.sequences().getLast().middle()).isEqualTo("PWIFYEDKV");
		}

		@Test
		void rejectsTheRejectedExample() {
			SequenceAnalysis analysis = SequenceDesign.analyze(REJECTED_EXAMPLE);

			assertThat(analysis.accepted()).isFalse();
			assertThat(analysis.commonPrefix()).isEqualTo("MAEG");
			assertThat(analysis.commonPostfix()).isEqualTo("RTPVNDK");
			assertThat(codes(analysis)).containsExactly(
					ViolationCode.PREFIX_TOO_SHORT, ViolationCode.MIDDLE_TOO_LONG);
			assertThat(analysis.violations().get(1).sequenceIndex()).isEqualTo(19);
			assertThat(analysis.sequences().getLast().middle()).isEqualTo("VIDEKWGSYPF");
		}
	}

	@Nested
	class MiddleLength {

		@ParameterizedTest
		@ValueSource(ints = { 2, 5, 9 })
		void acceptsMoreThanOneAndLessThanTen(int middleLength) {
			SequenceAnalysis analysis = SequenceDesign.analyze(withMiddleLength(middleLength));

			assertThat(analysis.violations()).isEmpty();
			assertThat(analysis.sequences()).allSatisfy(s -> assertThat(s.middle()).hasSize(middleLength));
		}

		@Test
		void rejectsOne() {
			SequenceAnalysis analysis = SequenceDesign.analyze(withMiddleLength(1));

			assertThat(codes(analysis)).hasSize(20).containsOnly(ViolationCode.MIDDLE_TOO_SHORT);
		}

		@Test
		void rejectsTen() {
			SequenceAnalysis analysis = SequenceDesign.analyze(withMiddleLength(10));

			assertThat(codes(analysis)).hasSize(20).containsOnly(ViolationCode.MIDDLE_TOO_LONG);
		}

		@Test
		void reportsOnlyTheSequencesThatBreakTheRule() {
			List<String> sequences = new ArrayList<>(withMiddleLength(5));
			sequences.set(3, "PPPPPRAAAAAAAAAAWQQQQQ");

			SequenceAnalysis analysis = SequenceDesign.analyze(sequences);

			assertThat(analysis.violations()).singleElement().satisfies(v -> {
				assertThat(v.code()).isEqualTo(ViolationCode.MIDDLE_TOO_LONG);
				assertThat(v.sequenceIndex()).isEqualTo(3);
				assertThat(v.message()).startsWith("Sequence 4 has 12 amino acids");
			});
		}
	}

	@Nested
	class PrefixAndPostfix {

		@Test
		void rejectsAPrefixOfFour() {
			List<String> sequences = withMiddleLength(5).stream().map(s -> s.substring(1)).toList();

			SequenceAnalysis analysis = SequenceDesign.analyze(sequences);

			assertThat(analysis.commonPrefix()).isEqualTo("PPPP");
			assertThat(codes(analysis)).containsExactly(ViolationCode.PREFIX_TOO_SHORT);
		}

		@Test
		void rejectsAPostfixOfFour() {
			List<String> sequences = withMiddleLength(5).stream().map(s -> s.substring(0, s.length() - 1)).toList();

			SequenceAnalysis analysis = SequenceDesign.analyze(sequences);

			assertThat(analysis.commonPostfix()).isEqualTo("QQQQ");
			assertThat(codes(analysis)).containsExactly(ViolationCode.POSTFIX_TOO_SHORT);
		}

		@Test
		void usesTheLongestCommonPrefixAndPostfix() {
			List<String> sequences = withMiddleLength(5).stream().map(s -> "MK" + s + "LE").toList();

			SequenceAnalysis analysis = SequenceDesign.analyze(sequences);

			assertThat(analysis.commonPrefix()).isEqualTo("MKPPPPP");
			assertThat(analysis.commonPostfix()).isEqualTo("QQQQQLE");
			assertThat(analysis.accepted()).isTrue();
		}

		@Test
		void neverLetsThePostfixOverlapThePrefix() {
			List<String> identical = Collections.nCopies(20, "MKTAYIAGSKLEA");

			SequenceAnalysis analysis = SequenceDesign.analyze(identical);

			assertThat(analysis.commonPrefix()).isEqualTo("MKTAYIAGSKLEA");
			assertThat(analysis.commonPostfix()).isEmpty();
			assertThat(codes(analysis)).contains(ViolationCode.POSTFIX_TOO_SHORT, ViolationCode.MIDDLE_TOO_SHORT);
		}

		@Test
		void handlesSequencesOfDifferentLengthsSharingTheirEnds() {
			List<String> sequences = new ArrayList<>(withMiddleLength(5));
			sequences.set(0, "PPPPPQQQQQ");

			SequenceAnalysis analysis = SequenceDesign.analyze(sequences);

			assertThat(analysis.commonPrefix()).isEqualTo("PPPPP");
			assertThat(analysis.commonPostfix()).isEqualTo("QQQQQ");
			assertThat(analysis.violations()).singleElement()
					.satisfies(v -> assertThat(v.code()).isEqualTo(ViolationCode.MIDDLE_TOO_SHORT));
		}
	}

	@Nested
	class AminoAcids {

		@Test
		void rejectsLettersThatAreNotAminoAcids() {
			List<String> sequences = new ArrayList<>(ACCEPTED_EXAMPLE);
			sequences.set(2, "MKTAYIAJOUJGSKLEA");

			SequenceAnalysis analysis = SequenceDesign.analyze(sequences);

			assertThat(analysis.violations()).singleElement().satisfies(v -> {
				assertThat(v.code()).isEqualTo(ViolationCode.INVALID_AMINO_ACID);
				assertThat(v.sequenceIndex()).isEqualTo(2);
				assertThat(v.message()).isEqualTo("Sequence 3 contains 'J', 'O', 'U', which are not amino acid codes.");
			});
		}

		@Test
		void acceptsAmbiguityCodes() {
			List<String> sequences = ACCEPTED_EXAMPLE.stream().map(s -> s.replace("VRNDQ", "BZXBZ")).toList();

			assertThat(SequenceDesign.analyze(sequences).accepted()).isTrue();
		}

		@Test
		void normalizeRemovesWhitespaceAndUppercases() {
			assertThat(SequenceDesign.normalize("  mkta yia\tvrn\n")).isEqualTo("MKTAYIAVRN");
		}
	}
}
