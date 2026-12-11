import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { messageErreurApi } from '../../core/api/message-erreur';
import { AuthentificationService } from '../../core/services/authentification.service';
import { motsDePasseConcordants } from '../../core/validateurs/mots-de-passe-concordants';

@Component({
  selector: 'app-profil-page',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './profil-page.html',
  styleUrl: './profil-page.scss',
})
export class ProfilPage {
  private readonly formulaireBuilder = inject(FormBuilder);
  private readonly authentificationService = inject(AuthentificationService);

  readonly utilisateur = this.authentificationService.utilisateur;
  readonly envoiProfil = signal(false);
  readonly erreurProfil = signal<string | null>(null);
  readonly succesProfil = signal<string | null>(null);
  readonly envoiEnCours = signal(false);
  readonly erreur = signal<string | null>(null);
  readonly succes = signal<string | null>(null);
  readonly formulaireProfil = this.formulaireBuilder.nonNullable.group({
    nomUtilisateur: [
      this.utilisateur()?.nomUtilisateur ?? '',
      [
        Validators.required,
        Validators.minLength(3),
        Validators.maxLength(30),
        Validators.pattern(/^[a-zA-Z0-9][a-zA-Z0-9._-]*$/),
      ],
    ],
  });
  readonly formulaire = this.formulaireBuilder.nonNullable.group(
    {
      motDePasseActuel: ['', [Validators.required, Validators.maxLength(64)]],
      nouveauMotDePasse: [
        '',
        [Validators.required, Validators.minLength(12), Validators.maxLength(64)],
      ],
      confirmationMotDePasse: ['', [Validators.required, Validators.maxLength(64)]],
    },
    { validators: [motsDePasseConcordants] },
  );

  soumettreProfil(): void {
    if (this.formulaireProfil.invalid || this.envoiProfil()) {
      this.formulaireProfil.markAllAsTouched();
      return;
    }

    this.erreurProfil.set(null);
    this.succesProfil.set(null);
    this.envoiProfil.set(true);
    const nomUtilisateur = this.formulaireProfil.controls.nomUtilisateur.value.trim();

    this.authentificationService
      .mettreAJourProfil({ nomUtilisateur })
      .pipe(finalize(() => this.envoiProfil.set(false)))
      .subscribe({
        next: (utilisateur) => {
          this.formulaireProfil.controls.nomUtilisateur.setValue(utilisateur.nomUtilisateur ?? '');
          this.succesProfil.set('Le nom d’utilisateur a été mis à jour.');
        },
        error: (erreur: unknown) =>
          this.erreurProfil.set(
            messageErreurApi(erreur, 'La mise à jour du profil a échoué.'),
          ),
      });
  }

  soumettre(): void {
    if (this.formulaire.invalid || this.envoiEnCours()) {
      this.formulaire.markAllAsTouched();
      return;
    }

    this.erreur.set(null);
    this.succes.set(null);
    this.envoiEnCours.set(true);
    const { motDePasseActuel, nouveauMotDePasse } = this.formulaire.getRawValue();

    this.authentificationService
      .changerMotDePasse({ motDePasseActuel, nouveauMotDePasse })
      .pipe(finalize(() => this.envoiEnCours.set(false)))
      .subscribe({
        next: () => {
          this.formulaire.reset();
          this.succes.set(
            'Le mot de passe a été modifié. Votre session reste active jusqu’à expiration.',
          );
        },
        error: (erreur: unknown) =>
          this.erreur.set(messageErreurApi(erreur, 'Le changement de mot de passe a échoué.')),
      });
  }
}
