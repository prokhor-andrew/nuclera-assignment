import { render, screen, within } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { SequenceTable } from './SequenceTable';

describe('SequenceTable', () => {
  it('splits each sequence into prefix, middle and postfix', () => {
    render(
      <SequenceTable
        sequences={[
          {
            sequence: 'MKTAYIAVRNDQGSKLEA',
            prefix: 'MKTAYIA',
            middle: 'VRNDQ',
            postfix: 'GSKLEA',
          },
        ]}
        invalidIndexes={new Set([0])}
      />,
    );

    const row = within(screen.getByRole('table', { name: 'Sequences' })).getAllByRole('row')[1];
    if (row === undefined) {
      throw new Error('missing row');
    }
    const parts = [...row.querySelectorAll('[data-part]')].map((el) => [
      el.getAttribute('data-part'),
      el.textContent,
    ]);

    expect(parts).toEqual([
      ['prefix', 'MKTAYIA'],
      ['middle', 'VRNDQ'],
      ['postfix', 'GSKLEA'],
    ]);
    expect(row).toHaveAttribute('aria-invalid', 'true');
    expect(within(row).getByText('5')).toBeInTheDocument();
  });
});
