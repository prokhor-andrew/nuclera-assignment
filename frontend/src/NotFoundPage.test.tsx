import { screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { renderRoute } from './test/renderRoute';

describe('NotFoundPage', () => {
  it('shows for unknown paths and links back home', async () => {
    const { user, router } = renderRoute('/nope');

    expect(await screen.findByRole('heading', { name: 'Page not found' })).toBeInTheDocument();

    await user.click(screen.getByRole('link', { name: 'Back to experiments' }));
    expect(router.state.location.pathname).toBe('/');
  });
});
