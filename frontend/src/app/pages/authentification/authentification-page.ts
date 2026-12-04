import { Component, computed, effect, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { messageErreurApi } from '../../core/api/message-erreur';
import { AuthentificationService } from '../../core/services/authentification.service';

@Component({
  selector: 'app-authentification-page',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './authentification-page.html',
  styleUrl: './authentification-page.scss'
})
export class AuthentificationPage {
  private readonly formulaireBuilder = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly routeur = inject(Router);
  private readonly authentificationService = inject(AuthentificationService);
  private readonly donneesRoute = toSignal(this.route.data, {
    initialValue: this.route.snapshot.data
  });

  readonly inscription = computed(() => this.donneesRoute()['mode'] === 'inscription');
  readonly envoiEnCours = signal(false);
  readonly erreur = signal<string | null>(null);
  readonly formulaire = this.formulaireBuilder.nonNullable.group({
    email: ['', [Validators.required, Validators.email, Validators.maxLength(254)]],
    motDePasse: ['', [Validators.required, Validators.maxLength(64)]]
  });

  constructor() {
    effect(() => {
      const validateursMotDePasse = this.inscription()
        ? [Validators.required, Validators.minLength(12), Validators.maxLength(64)]
        : [Validators.required, Validators.maxLength(64)];
      this.formulaire.controls.motDePasse.setValidators(validateursMotDePasse);
      this.formulaire.controls.motDePasse.updateValueAndValidity({ emitEvent: false });
    });
  }

  soumettre(): void {
    if (this.formulaire.invalid || this.envoiEnCours()) {
      this.formulaire.markAllAsTouched();
      return;
    }

    this.erreur.set(null);
    this.envoiEnCours.set(true);
    const requete = this.formulaire.getRawValue();
    const action = this.inscription()
      ? this.authentificationService.inscrire(requete)
      : this.authentificationService.connecter(requete);

    action.pipe(finalize(() => this.envoiEnCours.set(false))).subscribe({
      next: () => void this.routeur.navigateByUrl(this.destinationApresConnexion()),
      error: (erreur: unknown) =>
        this.erreur.set(messageErreurApi(
          erreur,
          this.inscription() ? "L'inscription a échoué." : 'La connexion a échoué.'
        ))
    });
  }

  private destinationApresConnexion(): string {
    const destination = this.route.snapshot.queryParamMap.get('retour');
    return destination?.startsWith('/') && !destination.startsWith('//')
      ? destination
      : '/groupes';
  }
}
