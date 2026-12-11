import { describe, expect, it } from 'vitest';
import { pasDevise, precisionDevise } from './precision-devise';

describe('précision des devises', () => {
  it('utilise les unités mineures connues et deux décimales pour les codes personnalisés', () => {
    expect(precisionDevise('USD')).toBe(2);
    expect(precisionDevise('TND')).toBe(3);
    expect(precisionDevise('JPY')).toBe(0);
    expect(precisionDevise('XYZ')).toBe(2);
  });

  it('fournit le pas de saisie correspondant à la devise', () => {
    expect(pasDevise('USD')).toBe('0.01');
    expect(pasDevise('TND')).toBe('0.001');
    expect(pasDevise('JPY')).toBe('1');
  });
});
