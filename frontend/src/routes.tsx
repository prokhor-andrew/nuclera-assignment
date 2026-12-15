import type { RouteObject } from 'react-router';
import { ExperimentListPage } from './experiments/ExperimentListPage';
import { Layout } from './Layout';
import { NotFoundPage } from './NotFoundPage';

export const routes: RouteObject[] = [
  {
    element: <Layout />,
    children: [
      { index: true, element: <ExperimentListPage /> },
      { path: '*', element: <NotFoundPage /> },
    ],
  },
];
