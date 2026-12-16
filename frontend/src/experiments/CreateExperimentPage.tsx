import { zodResolver } from '@hookform/resolvers/zod';
import Alert from '@mui/material/Alert';
import Box from '@mui/material/Box';
import Button from '@mui/material/Button';
import Stack from '@mui/material/Stack';
import TextField from '@mui/material/TextField';
import Typography from '@mui/material/Typography';
import { useEffect, useRef } from 'react';
import { Controller, useForm, useWatch } from 'react-hook-form';
import { Link as RouterLink, useNavigate } from 'react-router';
import { sequenceFont } from '../theme';
import { AnalysisResult } from './AnalysisResult';
import {
  experimentFormSchema,
  type ExperimentFormInput,
  type ExperimentFormOutput,
} from './experimentForm';
import { isDesignRejected, useCreateExperiment, useValidateSequences } from './queries';
import { ACCEPTED_EXAMPLE, parseSequences, REJECTED_EXAMPLE, SEQUENCE_COUNT } from './sequences';

export function CreateExperimentPage(): React.JSX.Element {
  const navigate = useNavigate();
  const createExperiment = useCreateExperiment();
  const validateSequences = useValidateSequences();

  const {
    handleSubmit,
    setValue,
    getValues,
    trigger,
    control,
    formState: { errors },
  } = useForm<ExperimentFormInput, unknown, ExperimentFormOutput>({
    resolver: zodResolver(experimentFormSchema),
    defaultValues: { name: '', sequences: '' },
  });

  const sequencesText = useWatch({ control, name: 'sequences' });
  const sequenceCount = parseSequences(sequencesText).length;

  // A result belongs to the sequences it was computed for; editing them clears it.
  const clearResults = (): void => {
    createExperiment.reset();
    validateSequences.reset();
  };

  const fillExample = (example: string[]): void => {
    setValue('sequences', example.join('\n'), { shouldValidate: true, shouldDirty: true });
    clearResults();
  };

  const checkDesign = async (): Promise<void> => {
    if (await trigger('sequences')) {
      validateSequences.mutate(parseSequences(getValues('sequences')));
    }
  };

  const onSubmit = (values: ExperimentFormOutput): void => {
    createExperiment.mutate(values, {
      onSuccess: (experiment) => {
        void navigate(`/experiments/${String(experiment.id)}`);
      },
    });
  };

  const analysis = isDesignRejected(createExperiment.error)
    ? createExperiment.error.body.analysis
    : validateSequences.data;

  const unexpectedError =
    (createExperiment.isError && !isDesignRejected(createExperiment.error)) ||
    validateSequences.isError;

  // The result appears below the form, usually off screen. Bring it into view
  // and move focus to it, so the user (and a screen reader) notices it.
  const resultRef = useRef<HTMLDivElement>(null);
  const hasResult = analysis !== undefined || unexpectedError;
  useEffect(() => {
    if (hasResult && resultRef.current !== null) {
      resultRef.current.focus({ preventScroll: true });
      resultRef.current.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
  }, [hasResult, analysis]);

  return (
    <Stack spacing={3}>
      <Typography variant="h4" component="h1">
        New experiment
      </Typography>

      <Stack component="form" spacing={3} noValidate onSubmit={handleSubmit(onSubmit)}>
        {/*
          Controlled fields (Controller, not register): the value goes through
          React, so MUI always knows the field has text and moves the label up,
          even when the value is set from code ("Use accepted example").
        */}
        <Controller
          name="name"
          control={control}
          render={({ field: { ref, ...field } }) => (
            <TextField
              {...field}
              inputRef={ref}
              label="Experiment name"
              required
              error={errors.name !== undefined}
              helperText={errors.name?.message}
            />
          )}
        />

        <Stack spacing={1}>
          <Controller
            name="sequences"
            control={control}
            render={({ field: { ref, onChange, ...field } }) => (
              <TextField
                {...field}
                inputRef={ref}
                onChange={(event) => {
                  onChange(event);
                  clearResults();
                }}
                label="Amino acid sequences"
                required
                multiline
                minRows={8}
                maxRows={24}
                placeholder={'MKTAYIAVRNDQGSKLEA\nMKTAYIAFPTLWGSKLEA\n…'}
                error={errors.sequences !== undefined}
                helperText={
                  errors.sequences?.message ??
                  `${String(sequenceCount)} / ${String(SEQUENCE_COUNT)} sequences, one per line`
                }
                slotProps={{ htmlInput: { spellCheck: false } }}
                sx={{ '& textarea': { fontFamily: sequenceFont } }}
              />
            )}
          />
          <Stack direction="row" spacing={1}>
            <Button
              size="small"
              onClick={() => {
                fillExample(ACCEPTED_EXAMPLE);
              }}
            >
              Use accepted example
            </Button>
            <Button
              size="small"
              onClick={() => {
                fillExample(REJECTED_EXAMPLE);
              }}
            >
              Use rejected example
            </Button>
          </Stack>
        </Stack>

        <Stack direction="row" spacing={2}>
          <Button type="submit" variant="contained" loading={createExperiment.isPending}>
            Create experiment
          </Button>
          <Button
            variant="outlined"
            loading={validateSequences.isPending}
            onClick={() => void checkDesign()}
          >
            Check design
          </Button>
          <Button component={RouterLink} to="/">
            Cancel
          </Button>
        </Stack>
      </Stack>

      {hasResult && (
        <Box
          ref={resultRef}
          tabIndex={-1}
          role="region"
          aria-label="Design check result"
          sx={{ outline: 'none', scrollMarginTop: 16 }}
        >
          {unexpectedError && (
            <Alert severity="error">Something went wrong. Please try again.</Alert>
          )}
          {analysis !== undefined && <AnalysisResult analysis={analysis} />}
        </Box>
      )}
    </Stack>
  );
}
