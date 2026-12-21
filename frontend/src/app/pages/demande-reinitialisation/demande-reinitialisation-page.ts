import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { messageErreurApi } from '../../core/api/message-erreur';
import { AuthentificationService } from '../../core/services/authentification.service';

@Component({
  selector: 'app-demande-reinitialisation-page',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './demande-reinitialisation-page.html',
  styleUrl: './demande-reinitialisation-page.scss',
})
export class DemandeReinitialisationPage {
  private readonly formulaireBuilder = inject(FormBuilder);
  private readonly authentificationService = inject(AuthentificationService);

  readonly envoiEnCours = signal(false);
  readonly erreur = signal<string | null>(null);
  readonly succes = signal<string | null>(null);
  readonly formulaire = this.formulaireBuilder.nonNullable.group({
    email: ['', [Validators.required, Validators.email, Validators.maxLength(254)]],
  });

  soumettre(): void {
    if (this.formulaire.invalid || this.envoiEnCours()) {
      this.formulaire.markAllAsTouched();
      return;
    }

    this.erreur.set(null);
    this.succes.set(null);
    this.envoiEnCours.set(true);
    this.authentificationService
      .demanderReinitialisation(this.formulaire.getRawValue())
      .pipe(finalize(() => this.envoiEnCours.set(false)))
      .subscribe({
        next: (reponse) => this.succes.set(reponse.message),
        error: (erreur: unknown) =>
          this.erreur.set(messageErreurApi(erreur, 'La demande de réinitialisation a échoué.')),
      });
  }
}
