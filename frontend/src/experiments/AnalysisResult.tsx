import Alert from '@mui/material/Alert';
import AlertTitle from '@mui/material/AlertTitle';
import Stack from '@mui/material/Stack';
import type { SequenceAnalysis } from '../api/types';
import { SequenceLegend, SequenceTable } from './SequenceTable';

/** Accepted or rejected, every broken rule, and the sequences split into their parts. */
export function AnalysisResult({ analysis }: { analysis: SequenceAnalysis }): React.JSX.Element {
  const invalidIndexes = new Set(
    analysis.violations.flatMap((v) => (v.sequenceIndex === null ? [] : [v.sequenceIndex])),
  );

  return (
    <Stack spacing={2}>
      {analysis.accepted ? (
        <Alert severity="success">
          <AlertTitle>The design meets all criteria</AlertTitle>
          Common prefix {analysis.commonPrefix} ({analysis.commonPrefix.length} amino acids), common
          postfix {analysis.commonPostfix} ({analysis.commonPostfix.length} amino acids).
        </Alert>
      ) : (
        <Alert severity="error">
          <AlertTitle>The design does not meet the criteria</AlertTitle>
          <Stack component="ul" sx={{ m: 0, pl: 2 }}>
            {analysis.violations.map((violation) => (
              <li key={`${violation.code}-${String(violation.sequenceIndex)}`}>
                {violation.message}
              </li>
            ))}
          </Stack>
        </Alert>
      )}
      <SequenceLegend />
      <SequenceTable sequences={analysis.sequences} invalidIndexes={invalidIndexes} />
    </Stack>
  );
}
