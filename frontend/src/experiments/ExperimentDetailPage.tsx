import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import DeleteOutlinedIcon from '@mui/icons-material/DeleteOutlined';
import Alert from '@mui/material/Alert';
import Box from '@mui/material/Box';
import Button from '@mui/material/Button';
import CircularProgress from '@mui/material/CircularProgress';
import Stack from '@mui/material/Stack';
import Typography from '@mui/material/Typography';
import { useState } from 'react';
import { Link as RouterLink, useNavigate, useParams } from 'react-router';
import { ApiError } from '../api/client';
import { NotFoundPage } from '../NotFoundPage';
import { AnalysisResult } from './AnalysisResult';
import { ConfirmDeleteDialog } from './ConfirmDeleteDialog';
import { formatDate } from './format';
import { useDeleteExperiment, useExperiment } from './queries';

export function ExperimentDetailPage(): React.JSX.Element {
  const id = Number(useParams().id);
  if (!Number.isSafeInteger(id) || id < 1) {
    return <NotFoundPage />;
  }
  return <ExperimentDetail id={id} />;
}

function ExperimentDetail({ id }: { id: number }): React.JSX.Element {
  const navigate = useNavigate();
  const experiment = useExperiment(id);
  const deleteExperiment = useDeleteExperiment();
  const [confirmingDelete, setConfirmingDelete] = useState(false);

  if (experiment.isPending) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', py: 6 }}>
        <CircularProgress aria-label="Loading experiment" />
      </Box>
    );
  }

  if (experiment.isError) {
    if (experiment.error instanceof ApiError && experiment.error.status === 404) {
      return <NotFoundPage />;
    }
    return (
      <Alert
        severity="error"
        action={
          <Button color="inherit" size="small" onClick={() => void experiment.refetch()}>
            Retry
          </Button>
        }
      >
        The experiment could not be loaded.
      </Alert>
    );
  }

  const { name, createdAt, analysis } = experiment.data;

  return (
    <Stack spacing={3}>
      <Box>
        <Button component={RouterLink} to="/" startIcon={<ArrowBackIcon />}>
          All experiments
        </Button>
      </Box>

      <Stack
        direction="row"
        spacing={2}
        sx={{ justifyContent: 'space-between', alignItems: 'flex-start' }}
      >
        <Box>
          <Typography variant="h4" component="h1" sx={{ wordBreak: 'break-word' }}>
            {name}
          </Typography>
          <Typography color="text.secondary">Created {formatDate(createdAt)}</Typography>
        </Box>
        <Button
          color="error"
          variant="outlined"
          startIcon={<DeleteOutlinedIcon />}
          onClick={() => {
            deleteExperiment.reset();
            setConfirmingDelete(true);
          }}
        >
          Delete
        </Button>
      </Stack>

      <AnalysisResult analysis={analysis} />

      <ConfirmDeleteDialog
        experiment={confirmingDelete ? { id, name } : null}
        deleting={deleteExperiment.isPending}
        failed={deleteExperiment.isError}
        onCancel={() => {
          setConfirmingDelete(false);
        }}
        onConfirm={() => {
          deleteExperiment.mutate(id, {
            onSuccess: () => {
              void navigate('/');
            },
          });
        }}
      />
    </Stack>
  );
}
