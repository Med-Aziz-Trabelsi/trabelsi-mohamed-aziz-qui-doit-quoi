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
    [10.255, false]
  ])('valide le montant %s selon les règles monétaires', (montant, valide) => {
    const controle = new FormControl(montant, montantValide);

    expect(controle.valid).toBe(valide);
  });

  it('exige au moins un participant', () => {
    expect(new FormControl<number[]>([], auMoinsUnParticipant).hasError('participantRequis')).toBe(true);
    expect(new FormControl([2], auMoinsUnParticipant).valid).toBe(true);
  });
});
