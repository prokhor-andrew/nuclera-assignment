import { screen, waitFor, within } from '@testing-library/react';
import { http, HttpResponse } from 'msw';
import { describe, expect, it } from 'vitest';
import type { ExperimentPage, ExperimentSummary } from '../api/types';
import { summary } from '../test/fixtures';
import { renderRoute } from '../test/renderRoute';
import { server } from '../test/server';

/** A fake backend holding `stored`, paged by `limit` like the real one (newest first). */
function serveExperiments(
  stored: ExperimentSummary[],
  limit: number,
): { requestedCursors: string[] } {
  const requestedCursors: string[] = [];
  server.use(
    http.get('*/api/experiments', ({ request }) => {
      const cursor = new URL(request.url).searchParams.get('cursor');
      requestedCursors.push(cursor ?? 'none');
      const older = stored.filter((e) => cursor === null || e.id < Number(cursor));
      const items = older.slice(0, limit);
      const last = items.at(-1);
      const page: ExperimentPage = {
        items,
        nextCursor: older.length > limit && last !== undefined ? last.id : null,
      };
      return HttpResponse.json(page);
    }),
  );
  return { requestedCursors };
}

describe('ExperimentListPage', () => {
  it('lists experiments with their common prefix and postfix', async () => {
    serveExperiments([summary(2, 'Kinase screen'), summary(1, 'Binder screen')], 20);

    renderRoute('/');

    expect(await screen.findByRole('heading', { name: 'Kinase screen' })).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Binder screen' })).toBeInTheDocument();
    expect(screen.getAllByText('MKTAYIA…GSKLEA')).toHaveLength(2);
    expect(screen.getByRole('link', { name: /Kinase screen/ })).toHaveAttribute(
      'href',
      '/experiments/2',
    );
    expect(screen.queryByRole('button', { name: 'Load more' })).not.toBeInTheDocument();
  });

  it('loads the next page with the cursor from the previous one', async () => {
    const stored = [5, 4, 3, 2, 1].map((id) => summary(id));
    const { requestedCursors } = serveExperiments(stored, 2);

    const { user } = renderRoute('/');
    expect(await screen.findByRole('heading', { name: 'Experiment 5' })).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: 'Load more' }));
    expect(await screen.findByRole('heading', { name: 'Experiment 3' })).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: 'Load more' }));
    expect(await screen.findByRole('heading', { name: 'Experiment 1' })).toBeInTheDocument();

    expect(requestedCursors).toEqual(['none', '4', '2']);
    expect(screen.getAllByRole('heading', { level: 2 })).toHaveLength(5);
    expect(screen.queryByRole('button', { name: 'Load more' })).not.toBeInTheDocument();
  });

  it('shows an empty state', async () => {
    serveExperiments([], 20);

    renderRoute('/');

    expect(
      await screen.findByText('No experiments yet. Create the first one.'),
    ).toBeInTheDocument();
  });

  it('shows an error with a retry button when loading fails', async () => {
    server.use(http.get('*/api/experiments', () => new HttpResponse(null, { status: 500 })));

    const { user } = renderRoute('/');

    expect(await screen.findByText('The experiments could not be loaded.')).toBeInTheDocument();

    serveExperiments([summary(1)], 20);
    await user.click(screen.getByRole('button', { name: 'Retry' }));
    expect(await screen.findByRole('heading', { name: 'Experiment 1' })).toBeInTheDocument();
  });

  it('deletes an experiment after confirmation', async () => {
    const stored = [summary(2, 'Keep me'), summary(1, 'Delete me')];
    serveExperiments(stored, 20);
    const deleted: string[] = [];
    server.use(
      http.delete('*/api/experiments/:id', ({ params }) => {
        deleted.push(String(params.id));
        stored.splice(
          stored.findIndex((e) => String(e.id) === params.id),
          1,
        );
        return new HttpResponse(null, { status: 204 });
      }),
    );

    const { user } = renderRoute('/');
    await user.click(await screen.findByRole('button', { name: 'Delete Delete me' }));

    const dialog = screen.getByRole('dialog', { name: 'Delete experiment?' });
    await user.click(within(dialog).getByRole('button', { name: 'Delete' }));

    await waitFor(() => {
      expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    });
    await waitFor(() => {
      expect(screen.queryByRole('heading', { name: 'Delete me' })).not.toBeInTheDocument();
    });
    expect(deleted).toEqual(['1']);
    expect(screen.getByRole('heading', { name: 'Keep me' })).toBeInTheDocument();
  });

  it('keeps the experiment when deletion is cancelled', async () => {
    serveExperiments([summary(1, 'Stay')], 20);

    const { user } = renderRoute('/');
    await user.click(await screen.findByRole('button', { name: 'Delete Stay' }));
    await user.click(screen.getByRole('button', { name: 'Cancel' }));

    await waitFor(() => {
      expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    });
    expect(screen.getByRole('heading', { name: 'Stay' })).toBeInTheDocument();
  });
});
