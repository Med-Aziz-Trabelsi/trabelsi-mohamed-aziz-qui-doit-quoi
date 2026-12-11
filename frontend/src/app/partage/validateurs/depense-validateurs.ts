import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

export function montantValide(precisionMaximale = 2): ValidatorFn {
  return (controle: AbstractControl): ValidationErrors | null => {
    const valeur = controle.value;

    if (valeur === null || valeur === undefined || valeur === '') {
      return null;
    }

    const partieDecimale = precisionMaximale === 0 ? '' : `(?:[.,]\\d{1,${precisionMaximale}})?`;
    const formatValide = new RegExp(`^\\d+${partieDecimale}$`).test(String(valeur));
    const montant = Number(valeur);

    return Number.isFinite(montant) && montant > 0 && formatValide
      ? null
      : { montantInvalide: true };
  };
}

export const auMoinsUnParticipant: ValidatorFn = (
  controle: AbstractControl,
): ValidationErrors | null => {
  const participants: unknown = controle.value;
  return Array.isArray(participants) && participants.length > 0
    ? null
    : { participantRequis: true };
};
