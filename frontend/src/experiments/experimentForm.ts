import { z } from 'zod';
import { parseSequences, SEQUENCE_COUNT } from './sequences';

/**
 * Checks the form can be sent at all: a name and 20 lines of letters.
 * Whether the letters are amino acids and the design rules hold is decided by
 * the backend, the single source of truth for those rules.
 */
export const experimentFormSchema = z.object({
  name: z.string().trim().min(1, 'Enter a name.').max(100, 'Use at most 100 characters.'),
  sequences: z
    .string()
    .transform(parseSequences)
    .superRefine((sequences, ctx) => {
      if (sequences.length !== SEQUENCE_COUNT) {
        ctx.addIssue({
          code: 'custom',
          message: `Enter exactly ${String(SEQUENCE_COUNT)} sequences, one per line. You have ${String(sequences.length)}.`,
        });
      }
      const invalidLine = sequences.findIndex((sequence) => !/^[A-Za-z]+$/.test(sequence));
      if (invalidLine !== -1) {
        ctx.addIssue({
          code: 'custom',
          message: `Sequence ${String(invalidLine + 1)} must contain letters only.`,
        });
      }
    }),
});

export type ExperimentFormInput = z.input<typeof experimentFormSchema>;
export type ExperimentFormOutput = z.output<typeof experimentFormSchema>;
