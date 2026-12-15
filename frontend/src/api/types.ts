import type { components } from './schema';

type Schemas = components['schemas'];

export type ExperimentSummary = Schemas['ExperimentSummary'];
export type ExperimentPage = Schemas['CursorPageExperimentSummary'];
export type ExperimentResponse = Schemas['ExperimentResponse'];
export type ExperimentRequest = Schemas['ExperimentRequest'];
export type SequenceAnalysis = Schemas['SequenceAnalysis'];
export type AnalyzedSequence = Schemas['AnalyzedSequence'];
export type Violation = Schemas['Violation'];
export type DesignRejectedProblem = Schemas['DesignRejectedProblem'];
