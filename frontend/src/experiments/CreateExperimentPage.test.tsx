import { screen, within } from '@testing-library/react';
import { http, HttpResponse } from 'msw';
import { describe, expect, it, vi } from 'vitest';
import type { DesignRejectedProblem, ExperimentRequest, SequenceAnalysis } from '../api/types';
import { experiment } from '../test/fixtures';
import { renderRoute } from '../test/renderRoute';
import { server } from '../test/server';
import { ACCEPTED_EXAMPLE, REJECTED_EXAMPLE } from './sequences';

const rejectedAnalysis: SequenceAnalysis = {
  commonPrefix: 'MAEG',
  commonPostfix: 'RTPVNDK',
  accepted: false,
  violations: [
    {
      code: 'PREFIX_TOO_SHORT',
      message: 'The longest common prefix is 4 amino acids long; it must be at least 5.',
      sequenceIndex: null,
    },
    {
      code: 'MIDDLE_TOO_LONG',
      message:
        'Sequence 20 has 11 amino acids between the common prefix and postfix; it must have at most 9.',
      sequenceIndex: 19,
    },
  ],
  sequences: REJECTED_EXAMPLE.map((sequence) => ({
    sequence,
    prefix: 'MAEG',
    middle: sequence.slice(4, -7),
    postfix: 'RTPVNDK',
  })),
};

const acceptedAnalysis: SequenceAnalysis = {
  commonPrefix: 'MKTAYIA',
  commonPostfix: 'GSKLEA',
  accepted: true,
  violations: [],
  sequences: ACCEPTED_EXAMPLE.map((sequence) => ({
    sequence,
    prefix: 'MKTAYIA',
    middle: sequence.slice(7, -6),
    postfix: 'GSKLEA',
  })),
};

describe('CreateExperimentPage', () => {
  it('counts the sequences as they are typed', async () => {
    const { user } = renderRoute('/experiments/new');

    const sequences = screen.getByRole('textbox', { name: /Amino acid sequences/ });
    await user.type(sequences, 'MKTAYIAVRNDQ{Enter}{Enter}MKTAY IAFP');

    expect(screen.getByText('2 / 20 sequences, one per line')).toBeInTheDocument();
  });

  it('moves the label out of the way when an example fills the field', async () => {
    const { user } = renderRoute('/experiments/new');
    const sequences = screen.getByRole('textbox', { name: /Amino acid sequences/ });
    const label = document.querySelector(`label[for="${sequences.id}"]`);

    expect(label).toHaveAttribute('data-shrink', 'false');
    await user.click(screen.getByRole('button', { name: 'Use rejected example' }));

    expect(sequences).toHaveValue(REJECTED_EXAMPLE.join('\n'));
    expect(label).toHaveAttribute('data-shrink', 'true');
  });

  it('explains what is missing without calling the backend', async () => {
    const { user } = renderRoute('/experiments/new');

    await user.type(screen.getByRole('textbox', { name: /Amino acid sequences/ }), 'MKTA1');
    await user.click(screen.getByRole('button', { name: 'Create experiment' }));

    expect(await screen.findByText('Enter a name.')).toBeInTheDocument();
    expect(
      screen.getByText('Enter exactly 20 sequences, one per line. You have 1.'),
    ).toBeInTheDocument();
  });

  it('rejects lines that are not letters', async () => {
    const { user } = renderRoute('/experiments/new');

    const lines = ['MKTAYIA-1GSKLEA', ...ACCEPTED_EXAMPLE.slice(1)];
    await user.click(screen.getByRole('textbox', { name: /Amino acid sequences/ }));
    await user.paste(lines.join('\n'));
    await user.click(screen.getByRole('button', { name: 'Check design' }));

    expect(await screen.findByText('Sequence 1 must contain letters only.')).toBeInTheDocument();
  });

  it('creates the experiment and opens it', async () => {
    let received: ExperimentRequest | undefined;
    server.use(
      http.post('*/api/experiments', async ({ request }) => {
        received = (await request.json()) as ExperimentRequest;
        return HttpResponse.json(experiment(7, 'Kinase screen'), { status: 201 });
      }),
    );
    const { user, router } = renderRoute('/experiments/new');

    await user.type(screen.getByRole('textbox', { name: /Experiment name/ }), '  Kinase screen ');
    await user.click(screen.getByRole('button', { name: 'Use accepted example' }));
    await user.click(screen.getByRole('button', { name: 'Create experiment' }));

    await vi.waitFor(() => {
      expect(router.state.location.pathname).toBe('/experiments/7');
    });
    expect(received).toEqual({ name: 'Kinase screen', sequences: ACCEPTED_EXAMPLE });
  });

  it('shows every broken rule when the backend rejects the design', async () => {
    server.use(
      http.post('*/api/experiments', () => {
        const problem: DesignRejectedProblem = {
          type: 'about:blank',
          title: 'Sequence design rejected',
          status: 422,
          detail: 'The sequences do not meet the design criteria.',
          instance: '/api/experiments',
          violations: rejectedAnalysis.violations,
          analysis: rejectedAnalysis,
        };
        return HttpResponse.json(problem, { status: 422 });
      }),
    );
    const scrollIntoView = vi.spyOn(Element.prototype, 'scrollIntoView');
    const { user, router } = renderRoute('/experiments/new');

    await user.type(screen.getByRole('textbox', { name: /Experiment name/ }), 'Binder screen');
    await user.click(screen.getByRole('button', { name: 'Use rejected example' }));
    await user.click(screen.getByRole('button', { name: 'Create experiment' }));

    expect(await screen.findByText('The design does not meet the criteria')).toBeInTheDocument();
    const result = screen.getByRole('region', { name: 'Design check result' });
    expect(result).toHaveFocus();
    expect(scrollIntoView).toHaveBeenCalled();
    expect(screen.getByText(/longest common prefix is 4 amino acids long/)).toBeInTheDocument();
    expect(screen.getByText(/Sequence 20 has 11 amino acids/)).toBeInTheDocument();

    const rows = within(screen.getByRole('table', { name: 'Sequences' })).getAllByRole('row');
    expect(rows).toHaveLength(21);
    expect(rows[20]).toHaveAttribute('aria-invalid', 'true');
    expect(rows[1]).toHaveAttribute('aria-invalid', 'false');
    expect(router.state.location.pathname).toBe('/experiments/new');
  });

  it('checks the design without creating anything, and clears the result on edit', async () => {
    let created = false;
    server.use(
      http.post('*/api/experiments/validate', () => HttpResponse.json(acceptedAnalysis)),
      http.post('*/api/experiments', () => {
        created = true;
        return new HttpResponse(null, { status: 500 });
      }),
    );
    const { user } = renderRoute('/experiments/new');

    await user.click(screen.getByRole('button', { name: 'Use accepted example' }));
    await user.click(screen.getByRole('button', { name: 'Check design' }));

    expect(await screen.findByText('The design meets all criteria')).toBeInTheDocument();
    expect(screen.getByText(/Common prefix MKTAYIA \(7 amino acids\)/)).toBeInTheDocument();
    expect(created).toBe(false);

    await user.type(screen.getByRole('textbox', { name: /Amino acid sequences/ }), 'A');
    expect(screen.queryByText('The design meets all criteria')).not.toBeInTheDocument();
  });

  it('says so when the backend fails unexpectedly', async () => {
    server.use(http.post('*/api/experiments', () => new HttpResponse(null, { status: 500 })));
    const { user } = renderRoute('/experiments/new');

    await user.type(screen.getByRole('textbox', { name: /Experiment name/ }), 'Screen');
    await user.click(screen.getByRole('button', { name: 'Use accepted example' }));
    await user.click(screen.getByRole('button', { name: 'Create experiment' }));

    expect(await screen.findByText('Something went wrong. Please try again.')).toBeInTheDocument();
  });
});
