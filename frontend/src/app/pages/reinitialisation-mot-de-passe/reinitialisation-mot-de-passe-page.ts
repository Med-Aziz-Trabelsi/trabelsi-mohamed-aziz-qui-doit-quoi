import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { messageErreurApi } from '../../core/api/message-erreur';
import { AuthentificationService } from '../../core/services/authentification.service';
import { motsDePasseConcordants } from '../../core/validateurs/mots-de-passe-concordants';

@Component({
  selector: 'app-reinitialisation-mot-de-passe-page',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './reinitialisation-mot-de-passe-page.html',
  styleUrl: './reinitialisation-mot-de-passe-page.scss',
})
export class ReinitialisationMotDePassePage {
  private readonly formulaireBuilder = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly authentificationService = inject(AuthentificationService);
  private readonly jeton = this.route.snapshot.queryParamMap.get('jeton');

  readonly jetonPresent = Boolean(this.jeton);
  readonly envoiEnCours = signal(false);
  readonly erreur = signal<string | null>(
    this.jeton ? null : 'Le lien de réinitialisation est invalide.',
  );
  readonly succes = signal(false);
  readonly formulaire = this.formulaireBuilder.nonNullable.group(
    {
      nouveauMotDePasse: [
        '',
        [Validators.required, Validators.minLength(12), Validators.maxLength(64)],
      ],
      confirmationMotDePasse: ['', [Validators.required, Validators.maxLength(64)]],
    },
    { validators: [motsDePasseConcordants] },
  );

  soumettre(): void {
    if (!this.jeton || this.formulaire.invalid || this.envoiEnCours()) {
      this.formulaire.markAllAsTouched();
      return;
    }

    this.erreur.set(null);
    this.succes.set(false);
    this.envoiEnCours.set(true);
    const { nouveauMotDePasse } = this.formulaire.getRawValue();
    this.authentificationService
      .reinitialiserMotDePasse({ jeton: this.jeton, nouveauMotDePasse })
      .pipe(finalize(() => this.envoiEnCours.set(false)))
      .subscribe({
        next: () => {
          this.formulaire.reset();
          this.succes.set(true);
        },
        error: (erreur: unknown) =>
          this.erreur.set(messageErreurApi(erreur, 'Le lien est invalide ou expiré.')),
      });
  }
}
