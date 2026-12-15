import { createTheme } from '@mui/material/styles';

export const theme = createTheme({
  // Light or dark, following the operating system.
  colorSchemes: { light: true, dark: true },
  typography: {
    fontFamily: 'system-ui, "Segoe UI", Roboto, sans-serif',
  },
});

/** Monospace, so the letters of different sequences line up in columns. */
export const sequenceFont = 'ui-monospace, "SF Mono", Menlo, Consolas, monospace';
