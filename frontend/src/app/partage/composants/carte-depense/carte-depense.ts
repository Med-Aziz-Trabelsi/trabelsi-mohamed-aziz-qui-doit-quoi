import { DatePipe } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DepenseReponse } from '../../../core/modeles/depense';
import { MontantPipe } from '../../pipes/montant.pipe';

@Component({
  selector: 'app-carte-depense',
  standalone: true,
  imports: [DatePipe, MontantPipe, RouterLink],
  templateUrl: './carte-depense.html',
  styleUrl: './carte-depense.scss',
})
export class CarteDepense {
  @Input({ required: true }) depense!: DepenseReponse;
  @Input() devise = 'EUR';
  @Input() peutSupprimer = true;
  @Output() supprimer = new EventEmitter<DepenseReponse>();
}
