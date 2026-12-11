import { FormControl } from '@angular/forms';
import { describe, expect, it } from 'vitest';
import { auMoinsUnParticipant, montantValide } from './depense-validateurs';

describe('validateurs de dépense', () => {
  it.each([
    [0.01, true],
    [10, true],
    [10.25, true],
    [0, false],
    [-1, false],
    [10.255, false],
  ])('valide le montant %s selon les règles monétaires', (montant, valide) => {
    const controle = new FormControl(montant, montantValide(2));

    expect(controle.valid).toBe(valide);
  });

  it('adapte la précision aux devises qui ont trois ou zéro décimale', () => {
    expect(new FormControl(10.123, montantValide(3)).valid).toBe(true);
    expect(new FormControl(10.1234, montantValide(3)).valid).toBe(false);
    expect(new FormControl(10, montantValide(0)).valid).toBe(true);
    expect(new FormControl(10.5, montantValide(0)).valid).toBe(false);
  });

  it('exige au moins un participant', () => {
    expect(new FormControl<number[]>([], auMoinsUnParticipant).hasError('participantRequis')).toBe(
      true,
    );
    expect(new FormControl([2], auMoinsUnParticipant).valid).toBe(true);
  });
});
