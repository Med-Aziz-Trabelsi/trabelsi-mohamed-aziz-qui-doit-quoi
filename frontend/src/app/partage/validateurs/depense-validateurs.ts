import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

export const montantValide: ValidatorFn = (controle: AbstractControl): ValidationErrors | null => {
  const valeur = controle.value;

  if (valeur === null || valeur === undefined || valeur === '') {
    return null;
  }

  const montant = Number(valeur);
  const formatValide = /^\d+(?:[.,]\d{1,2})?$/.test(String(valeur));

  return Number.isFinite(montant) && montant > 0 && formatValide ? null : { montantInvalide: true };
};

export const auMoinsUnParticipant: ValidatorFn = (
  controle: AbstractControl
): ValidationErrors | null => {
  const participants: unknown = controle.value;
  return Array.isArray(participants) && participants.length > 0 ? null : { participantRequis: true };
};
