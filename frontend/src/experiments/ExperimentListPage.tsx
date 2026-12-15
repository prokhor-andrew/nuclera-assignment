import AddIcon from '@mui/icons-material/Add';
import DeleteOutlinedIcon from '@mui/icons-material/DeleteOutlined';
import Alert from '@mui/material/Alert';
import Box from '@mui/material/Box';
import Button from '@mui/material/Button';
import Card from '@mui/material/Card';
import CardActionArea from '@mui/material/CardActionArea';
import CircularProgress from '@mui/material/CircularProgress';
import IconButton from '@mui/material/IconButton';
import Stack from '@mui/material/Stack';
import Tooltip from '@mui/material/Tooltip';
import Typography from '@mui/material/Typography';
import { useState } from 'react';
import { Link as RouterLink } from 'react-router';
import type { ExperimentSummary } from '../api/types';
import { sequenceFont } from '../theme';
import { ConfirmDeleteDialog } from './ConfirmDeleteDialog';
import { formatDate } from './format';
import { useDeleteExperiment, useExperiments } from './queries';

export function ExperimentListPage(): React.JSX.Element {
  const experiments = useExperiments();
  const deleteExperiment = useDeleteExperiment();
  const [toDelete, setToDelete] = useState<ExperimentSummary | null>(null);

  const items = experiments.data?.pages.flatMap((page) => page.items) ?? [];

  return (
    <Stack spacing={3}>
      <Stack direction="row" sx={{ justifyContent: 'space-between', alignItems: 'center' }}>
        <Typography variant="h4" component="h1">
          Experiments
        </Typography>
        <Button
          component={RouterLink}
          to="/experiments/new"
          variant="contained"
          startIcon={<AddIcon />}
        >
          New experiment
        </Button>
      </Stack>

      {experiments.isPending && (
        <Box sx={{ display: 'flex', justifyContent: 'center', py: 6 }}>
          <CircularProgress aria-label="Loading experiments" />
        </Box>
      )}

      {experiments.isError && (
        <Alert
          severity="error"
          action={
            <Button color="inherit" size="small" onClick={() => void experiments.refetch()}>
              Retry
            </Button>
          }
        >
          The experiments could not be loaded.
        </Alert>
      )}

      {experiments.isSuccess && items.length === 0 && (
        <Typography color="text.secondary" sx={{ py: 6, textAlign: 'center' }}>
          No experiments yet. Create the first one.
        </Typography>
      )}

      {items.length > 0 && (
        <Stack component="ul" spacing={1.5} sx={{ listStyle: 'none', p: 0, m: 0 }}>
          {items.map((experiment) => (
            <Card component="li" key={experiment.id} variant="outlined" sx={{ display: 'flex' }}>
              <CardActionArea
                component={RouterLink}
                to={`/experiments/${String(experiment.id)}`}
                sx={{ p: 2 }}
              >
                <Typography variant="h6" component="h2">
                  {experiment.name}
                </Typography>
                <Typography variant="body2" color="text.secondary">
                  {formatDate(experiment.createdAt)}
                </Typography>
                <Typography variant="body2" sx={{ fontFamily: sequenceFont, mt: 1 }}>
                  {experiment.commonPrefix}…{experiment.commonPostfix}
                </Typography>
              </CardActionArea>
              <Box sx={{ display: 'flex', alignItems: 'center', px: 1 }}>
                <Tooltip title="Delete">
                  <IconButton
                    aria-label={`Delete ${experiment.name}`}
                    onClick={() => {
                      deleteExperiment.reset();
                      setToDelete(experiment);
                    }}
                  >
                    <DeleteOutlinedIcon />
                  </IconButton>
                </Tooltip>
              </Box>
            </Card>
          ))}
        </Stack>
      )}

      {experiments.hasNextPage && (
        <Box sx={{ display: 'flex', justifyContent: 'center' }}>
          <Button
            variant="outlined"
            loading={experiments.isFetchingNextPage}
            onClick={() => void experiments.fetchNextPage()}
          >
            Load more
          </Button>
        </Box>
      )}

      <ConfirmDeleteDialog
        experiment={toDelete}
        deleting={deleteExperiment.isPending}
        failed={deleteExperiment.isError}
        onCancel={() => {
          setToDelete(null);
        }}
        onConfirm={(id) => {
          deleteExperiment.mutate(id, {
            onSuccess: () => {
              setToDelete(null);
            },
          });
        }}
      />
    </Stack>
  );
}
