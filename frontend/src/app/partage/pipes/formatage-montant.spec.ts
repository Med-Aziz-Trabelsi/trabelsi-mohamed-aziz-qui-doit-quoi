import { describe, expect, it } from 'vitest';
import { MontantPipe } from './montant.pipe';
import { SoldeLibellePipe } from './solde-libelle.pipe';

describe('pipes monétaires', () => {
  it('formate un montant dans la devise demandée', () => {
    expect(new MontantPipe().transform(12.5, 'EUR')).toContain('12,50');
    expect(new MontantPipe().transform(12.345, 'TND')).toContain('12,345');
  });

  it('décrit un solde positif, négatif ou nul en français', () => {
    const pipe = new SoldeLibellePipe();

    expect(pipe.transform(5, 'EUR')).toContain('À recevoir');
    expect(pipe.transform(-5, 'EUR')).toContain('Doit');
    expect(pipe.transform(0, 'EUR')).toBe('Soldé');
  });
});
