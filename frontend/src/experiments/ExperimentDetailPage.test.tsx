import { screen, waitFor, within } from '@testing-library/react';
import { http, HttpResponse } from 'msw';
import { describe, expect, it } from 'vitest';
import type { ExperimentPage } from '../api/types';
import { experiment } from '../test/fixtures';
import { renderRoute } from '../test/renderRoute';
import { server } from '../test/server';

describe('ExperimentDetailPage', () => {
  it('shows the experiment with its sequences split into parts', async () => {
    server.use(http.get('*/api/experiments/7', () => HttpResponse.json(experiment(7, 'Kinase'))));

    renderRoute('/experiments/7');

    expect(await screen.findByRole('heading', { name: 'Kinase' })).toBeInTheDocument();
    expect(screen.getByText('The design meets all criteria')).toBeInTheDocument();
    const table = within(screen.getByRole('table', { name: 'Sequences' }));
    expect(table.getAllByRole('row')).toHaveLength(4);
    expect(table.getByText('CASTNQGHR')).toBeInTheDocument();
  });

  it('shows not found for an unknown experiment', async () => {
    server.use(
      http.get('*/api/experiments/99', () =>
        HttpResponse.json({ status: 404, title: 'Experiment not found' }, { status: 404 }),
      ),
    );

    renderRoute('/experiments/99');

    expect(await screen.findByRole('heading', { name: 'Page not found' })).toBeInTheDocument();
  });

  it('shows not found for an id that is not a number, without calling the backend', () => {
    renderRoute('/experiments/abc');

    expect(screen.getByRole('heading', { name: 'Page not found' })).toBeInTheDocument();
  });

  it('deletes the experiment and goes back to the list', async () => {
    const page: ExperimentPage = { items: [], nextCursor: null };
    let deleted = false;
    server.use(
      http.get('*/api/experiments/7', () => HttpResponse.json(experiment(7, 'Kinase'))),
      http.delete('*/api/experiments/7', () => {
        deleted = true;
        return new HttpResponse(null, { status: 204 });
      }),
      http.get('*/api/experiments', () => HttpResponse.json(page)),
    );
    const { user, router } = renderRoute('/experiments/7');

    await user.click(await screen.findByRole('button', { name: 'Delete' }));
    const dialog = screen.getByRole('dialog', { name: 'Delete experiment?' });
    await user.click(within(dialog).getByRole('button', { name: 'Delete' }));

    await waitFor(() => {
      expect(router.state.location.pathname).toBe('/');
    });
    expect(deleted).toBe(true);
  });

  it('keeps the dialog open with an error when deletion fails', async () => {
    server.use(
      http.get('*/api/experiments/7', () => HttpResponse.json(experiment(7, 'Kinase'))),
      http.delete('*/api/experiments/7', () => new HttpResponse(null, { status: 500 })),
    );
    const { user, router } = renderRoute('/experiments/7');

    await user.click(await screen.findByRole('button', { name: 'Delete' }));
    const dialog = screen.getByRole('dialog', { name: 'Delete experiment?' });
    await user.click(within(dialog).getByRole('button', { name: 'Delete' }));

    expect(
      await within(dialog).findByText('The experiment could not be deleted. Please try again.'),
    ).toBeInTheDocument();
    expect(router.state.location.pathname).toBe('/experiments/7');
  });
});
