export function precisionDevise(devise: string): number {
  return (
    new Intl.NumberFormat('en-US', { style: 'currency', currency: devise }).resolvedOptions()
      .maximumFractionDigits ?? 2
  );
}

export function pasDevise(devise: string): string {
  const precision = precisionDevise(devise);
  return precision === 0 ? '1' : (1 / 10 ** precision).toFixed(precision);
}
