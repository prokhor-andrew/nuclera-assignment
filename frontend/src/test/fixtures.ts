import type { ExperimentResponse, ExperimentSummary } from '../api/types';

export function summary(id: number, name = `Experiment ${String(id)}`): ExperimentSummary {
  return {
    id,
    name,
    createdAt: '2026-12-13T10:00:00Z',
    commonPrefix: 'MKTAYIA',
    commonPostfix: 'GSKLEA',
  };
}

export function experiment(id: number, name = `Experiment ${String(id)}`): ExperimentResponse {
  const middles = ['VRNDQ', 'FPTLW', 'CASTNQGHR'];
  return {
    id,
    name,
    createdAt: '2026-12-13T10:00:00Z',
    analysis: {
      commonPrefix: 'MKTAYIA',
      commonPostfix: 'GSKLEA',
      accepted: true,
      violations: [],
      sequences: middles.map((middle) => ({
        sequence: `MKTAYIA${middle}GSKLEA`,
        prefix: 'MKTAYIA',
        middle,
        postfix: 'GSKLEA',
      })),
    },
  };
}
