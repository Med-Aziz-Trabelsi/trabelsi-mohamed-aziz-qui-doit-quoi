import {
  Component,
  EventEmitter,
  Input,
  OnChanges,
  Output,
  SimpleChanges,
  inject,
} from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { DepenseReponse, DepenseRequete } from '../../../core/modeles/depense';
import { MembreReponse } from '../../../core/modeles/membre';
import { pasDevise, precisionDevise } from '../../formatage/precision-devise';
import { auMoinsUnParticipant, montantValide } from '../../validateurs/depense-validateurs';

@Component({
  selector: 'app-formulaire-depense',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './formulaire-depense.html',
  styleUrl: './formulaire-depense.scss',
})
export class FormulaireDepense implements OnChanges {
  private readonly fb = inject(FormBuilder);

  @Input({ required: true }) groupeId!: number;
  @Input() devise = 'USD';
  @Input() membres: MembreReponse[] = [];
  @Input() depense: DepenseReponse | null = null;
  @Input() enregistrement = false;
  @Input() erreur: string | null = null;
  @Output() enregistrer = new EventEmitter<DepenseRequete>();
  @Output() annuler = new EventEmitter<void>();

  readonly formulaire = this.fb.nonNullable.group({
    titre: ['', [Validators.required, Validators.maxLength(150)]],
    montant: [0, [Validators.required, montantValide(2)]],
    date: ['', Validators.required],
    payeurId: [0, [Validators.required, Validators.min(1)]],
    participantsIds: this.fb.nonNullable.control<number[]>([], [auMoinsUnParticipant]),
  });

  ngOnChanges(changements: SimpleChanges): void {
    if (changements['devise']) {
      this.mettreAJourValidateurMontant();
    }

    if (!changements['depense'] && !changements['groupeId']) {
      return;
    }

    this.formulaire.reset({
      titre: this.depense?.titre ?? '',
      montant: this.depense?.montant ?? 0,
      date: this.depense?.date ?? this.dateDuJour(),
      payeurId: this.depense?.payeurId ?? 0,
      participantsIds: this.depense ? [...this.depense.participantsIds] : [],
    });
  }

  get nombreDecimalesMontant(): number {
    return precisionDevise(this.devise);
  }

  get pasMontant(): string {
    return pasDevise(this.devise);
  }

  basculerParticipant(membreId: number, evenement: Event): void {
    const selectionnes = this.formulaire.controls.participantsIds.value;
    const coche = (evenement.currentTarget as HTMLInputElement).checked;
    const participants = coche
      ? [...selectionnes, membreId]
      : selectionnes.filter((id) => id !== membreId);

    this.formulaire.controls.participantsIds.setValue(participants);
    this.formulaire.controls.participantsIds.markAsTouched();
  }

  soumettre(): void {
    if (this.formulaire.invalid) {
      this.formulaire.markAllAsTouched();
      return;
    }

    const valeurs = this.formulaire.getRawValue();
    this.enregistrer.emit({ ...valeurs, groupeId: this.groupeId });
  }

  private dateDuJour(): string {
    const date = new Date();
    const mois = String(date.getMonth() + 1).padStart(2, '0');
    const jour = String(date.getDate()).padStart(2, '0');
    return `${date.getFullYear()}-${mois}-${jour}`;
  }

  private mettreAJourValidateurMontant(): void {
    const controle = this.formulaire.controls.montant;
    controle.setValidators([Validators.required, montantValide(this.nombreDecimalesMontant)]);
    controle.updateValueAndValidity({ emitEvent: false });
  }
}
