import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { messageErreurApi } from '../../core/api/message-erreur';
import { AuthentificationService } from '../../core/services/authentification.service';

@Component({
  selector: 'app-verification-courriel-page',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './verification-courriel-page.html',
  styleUrl: './verification-courriel-page.scss',
})
export class VerificationCourrielPage implements OnInit {
  private readonly formulaireBuilder = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly authentificationService = inject(AuthentificationService);
  private readonly jeton = this.route.snapshot.queryParamMap.get('jeton');

  readonly verificationEnCours = signal(false);
  readonly renvoiEnCours = signal(false);
  readonly verificationReussie = signal(false);
  readonly erreur = signal<string | null>(null);
  readonly succes = signal<string | null>(
    this.route.snapshot.queryParamMap.has('inscription')
      ? 'Votre compte est créé. Consultez votre boîte courriel pour vérifier votre adresse.'
      : null,
  );
  readonly formulaire = this.formulaireBuilder.nonNullable.group({
    email: ['', [Validators.required, Validators.email, Validators.maxLength(254)]],
  });

  ngOnInit(): void {
    if (!this.jeton) {
      return;
    }

    this.verificationEnCours.set(true);
    this.authentificationService
      .verifierCourriel({ jeton: this.jeton })
      .pipe(finalize(() => this.verificationEnCours.set(false)))
      .subscribe({
        next: (reponse) => {
          this.verificationReussie.set(true);
          this.succes.set(reponse.message);
          this.erreur.set(null);
        },
        error: (erreur: unknown) =>
          this.erreur.set(
            messageErreurApi(erreur, 'Le lien de vérification est invalide ou expiré.'),
          ),
      });
  }

  renvoyerLien(): void {
    if (this.formulaire.invalid || this.renvoiEnCours()) {
      this.formulaire.markAllAsTouched();
      return;
    }

    this.erreur.set(null);
    this.succes.set(null);
    this.renvoiEnCours.set(true);
    this.authentificationService
      .renvoyerVerification(this.formulaire.getRawValue())
      .pipe(finalize(() => this.renvoiEnCours.set(false)))
      .subscribe({
        next: (reponse) => this.succes.set(reponse.message),
        error: (erreur: unknown) =>
          this.erreur.set(messageErreurApi(erreur, 'La demande de renvoi a échoué.')),
      });
  }
}
