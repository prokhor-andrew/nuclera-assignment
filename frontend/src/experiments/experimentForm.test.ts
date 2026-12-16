import { describe, expect, it } from 'vitest';
import { experimentFormSchema } from './experimentForm';
import { ACCEPTED_EXAMPLE, parseSequences } from './sequences';

describe('parseSequences', () => {
  it('splits lines, drops whitespace and blank lines', () => {
    expect(parseSequences('  MKTA YIA \n\n\tGSKLEA\r\n')).toEqual(['MKTAYIA', 'GSKLEA']);
  });
});

describe('experimentFormSchema', () => {
  it('trims the name and turns the text into a list of sequences', () => {
    const result = experimentFormSchema.parse({
      name: '  Screen  ',
      sequences: ACCEPTED_EXAMPLE.join('\n'),
    });

    expect(result).toEqual({ name: 'Screen', sequences: ACCEPTED_EXAMPLE });
  });

  it('allows lowercase letters, which the backend uppercases', () => {
    const lowercase = ACCEPTED_EXAMPLE.map((s) => s.toLowerCase()).join('\n');

    expect(experimentFormSchema.safeParse({ name: 'x', sequences: lowercase }).success).toBe(true);
  });

  it('rejects a name over 100 characters', () => {
    const result = experimentFormSchema.safeParse({
      name: 'x'.repeat(101),
      sequences: ACCEPTED_EXAMPLE.join('\n'),
    });

    expect(result.error?.issues.map((i) => i.message)).toEqual(['Use at most 100 characters.']);
  });

  it('requires exactly 20 sequences', () => {
    const result = experimentFormSchema.safeParse({
      name: 'x',
      sequences: [...ACCEPTED_EXAMPLE, 'MKTAYIAVRNDQGSKLEA'].join('\n'),
    });

    expect(result.error?.issues.map((i) => i.message)).toEqual([
      'Enter exactly 20 sequences, one per line. You have 21.',
    ]);
  });
});
