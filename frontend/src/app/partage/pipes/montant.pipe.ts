import { Pipe, PipeTransform } from '@angular/core';

export function formaterMontant(montant: number, devise = 'USD'): string {
  return new Intl.NumberFormat('fr-FR', { style: 'currency', currency: devise }).format(montant);
}

@Pipe({
  name: 'montant',
  standalone: true,
})
export class MontantPipe implements PipeTransform {
  transform(montant: number, devise = 'USD'): string {
    return formaterMontant(montant, devise);
  }
}
