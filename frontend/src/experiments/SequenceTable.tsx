import Box from '@mui/material/Box';
import Stack from '@mui/material/Stack';
import { alpha, type Theme } from '@mui/material/styles';
import Table from '@mui/material/Table';
import TableBody from '@mui/material/TableBody';
import TableCell from '@mui/material/TableCell';
import TableContainer from '@mui/material/TableContainer';
import TableHead from '@mui/material/TableHead';
import TableRow from '@mui/material/TableRow';
import Typography from '@mui/material/Typography';
import type { AnalyzedSequence } from '../api/types';
import { sequenceFont } from '../theme';

/** Same colors as the exercise: prefix blue, middle yellow, postfix red. */
const partColors = {
  prefix: (theme: Theme) => alpha(theme.palette.info.main, 0.25),
  middle: (theme: Theme) => alpha(theme.palette.warning.main, 0.3),
  postfix: (theme: Theme) => alpha(theme.palette.error.main, 0.22),
};

type Part = keyof typeof partColors;

function Segment({ part, text }: { part: Part; text: string }): React.JSX.Element {
  return (
    <Box component="span" data-part={part} sx={{ bgcolor: partColors[part], py: 0.25 }}>
      {text}
    </Box>
  );
}

export function SequenceLegend(): React.JSX.Element {
  return (
    <Stack direction="row" spacing={2} sx={{ fontSize: 'body2.fontSize' }}>
      {(['prefix', 'middle', 'postfix'] as const).map((part) => (
        <Stack key={part} direction="row" spacing={0.75} sx={{ alignItems: 'center' }}>
          <Box sx={{ width: 14, height: 14, borderRadius: 0.5, bgcolor: partColors[part] }} />
          <Typography variant="body2">
            {part === 'prefix' ? 'Common prefix' : part === 'middle' ? 'Middle' : 'Common postfix'}
          </Typography>
        </Stack>
      ))}
    </Stack>
  );
}

interface SequenceTableProps {
  sequences: AnalyzedSequence[];
  /** Zero-based indexes of sequences that break a rule; their row is marked. */
  invalidIndexes?: ReadonlySet<number>;
}

export function SequenceTable({
  sequences,
  invalidIndexes = new Set(),
}: SequenceTableProps): React.JSX.Element {
  return (
    <TableContainer>
      <Table size="small" aria-label="Sequences">
        <TableHead>
          <TableRow>
            <TableCell>#</TableCell>
            <TableCell>Sequence</TableCell>
            <TableCell align="right">Middle length</TableCell>
          </TableRow>
        </TableHead>
        <TableBody>
          {sequences.map((sequence, index) => {
            const invalid = invalidIndexes.has(index);
            return (
              <TableRow
                // Sequences can repeat, so the position is the identity.
                key={index}
                aria-invalid={invalid}
                sx={invalid ? { outline: 2, outlineColor: 'error.main', outlineOffset: -2 } : {}}
              >
                <TableCell sx={{ color: 'text.secondary', width: 48 }}>{index + 1}</TableCell>
                <TableCell sx={{ fontFamily: sequenceFont, whiteSpace: 'nowrap' }}>
                  <Segment part="prefix" text={sequence.prefix} />
                  <Segment part="middle" text={sequence.middle} />
                  <Segment part="postfix" text={sequence.postfix} />
                </TableCell>
                <TableCell
                  align="right"
                  sx={invalid ? { color: 'error.main', fontWeight: 'bold' } : {}}
                >
                  {sequence.middle.length}
                </TableCell>
              </TableRow>
            );
          })}
        </TableBody>
      </Table>
    </TableContainer>
  );
}
