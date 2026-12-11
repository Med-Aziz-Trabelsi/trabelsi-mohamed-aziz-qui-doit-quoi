import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

export const motsDePasseConcordants: ValidatorFn = (
  controle: AbstractControl,
): ValidationErrors | null => {
  const nouveauMotDePasse = controle.get('nouveauMotDePasse')?.value;
  const confirmationMotDePasse = controle.get('confirmationMotDePasse')?.value;

  return nouveauMotDePasse && confirmationMotDePasse && nouveauMotDePasse !== confirmationMotDePasse
    ? { motsDePasseDifferents: true }
    : null;
};
