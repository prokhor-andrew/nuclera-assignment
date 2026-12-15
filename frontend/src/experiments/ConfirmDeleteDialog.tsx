import Alert from '@mui/material/Alert';
import Button from '@mui/material/Button';
import Dialog from '@mui/material/Dialog';
import DialogActions from '@mui/material/DialogActions';
import DialogContent from '@mui/material/DialogContent';
import DialogContentText from '@mui/material/DialogContentText';
import DialogTitle from '@mui/material/DialogTitle';

interface ConfirmDeleteDialogProps {
  /** The experiment to delete; the dialog is open while this is set. */
  experiment: { id: number; name: string } | null;
  deleting: boolean;
  failed: boolean;
  onCancel: () => void;
  onConfirm: (id: number) => void;
}

export function ConfirmDeleteDialog({
  experiment,
  deleting,
  failed,
  onCancel,
  onConfirm,
}: ConfirmDeleteDialogProps): React.JSX.Element {
  return (
    <Dialog open={experiment !== null} onClose={onCancel} aria-labelledby="delete-dialog-title">
      <DialogTitle id="delete-dialog-title">Delete experiment?</DialogTitle>
      <DialogContent>
        <DialogContentText>
          &ldquo;{experiment?.name}&rdquo; will be deleted for everyone. This can&apos;t be undone.
        </DialogContentText>
        {failed && (
          <Alert severity="error" sx={{ mt: 2 }}>
            The experiment could not be deleted. Please try again.
          </Alert>
        )}
      </DialogContent>
      <DialogActions>
        <Button onClick={onCancel}>Cancel</Button>
        <Button
          color="error"
          variant="contained"
          loading={deleting}
          onClick={() => {
            if (experiment !== null) {
              onConfirm(experiment.id);
            }
          }}
        >
          Delete
        </Button>
      </DialogActions>
    </Dialog>
  );
}
