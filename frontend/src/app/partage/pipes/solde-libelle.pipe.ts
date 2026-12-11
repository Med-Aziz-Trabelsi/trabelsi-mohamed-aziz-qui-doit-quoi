import { Pipe, PipeTransform } from '@angular/core';
import { formaterMontant } from './montant.pipe';

@Pipe({
  name: 'soldeLibelle',
  standalone: true,
})
export class SoldeLibellePipe implements PipeTransform {
  transform(solde: number, devise = 'USD'): string {
    if (solde > 0) {
      return `À recevoir ${formaterMontant(solde, devise)}`;
    }

    if (solde < 0) {
      return `Doit ${formaterMontant(Math.abs(solde), devise)}`;
    }

    return 'Soldé';
  }
}
