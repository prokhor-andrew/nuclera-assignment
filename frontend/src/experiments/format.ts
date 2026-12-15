const dateFormat = new Intl.DateTimeFormat(undefined, { dateStyle: 'medium', timeStyle: 'short' });

/** "16 Dec 2026, 09:41" in the user's own locale and time zone. */
export function formatDate(isoDate: string): string {
  return dateFormat.format(new Date(isoDate));
}
