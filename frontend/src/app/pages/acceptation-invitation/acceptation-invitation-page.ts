import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { messageErreurApi } from '../../core/api/message-erreur';
import { InvitationGroupeService } from '../../core/services/invitation-groupe.service';

@Component({
  selector: 'app-acceptation-invitation-page',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './acceptation-invitation-page.html',
  styleUrl: './acceptation-invitation-page.scss',
})
export class AcceptationInvitationPage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly invitationGroupeService = inject(InvitationGroupeService);

  readonly enCours = signal(true);
  readonly erreur = signal<string | null>(null);
  readonly groupeId = signal<number | null>(null);
  readonly groupeNom = signal<string | null>(null);

  ngOnInit(): void {
    const jeton = this.route.snapshot.queryParamMap.get('jeton');
    if (!jeton) {
      this.erreur.set('Le lien d’invitation est invalide ou incomplet.');
      this.enCours.set(false);
      return;
    }

    this.invitationGroupeService
      .accepter(jeton)
      .pipe(finalize(() => this.enCours.set(false)))
      .subscribe({
        next: (reponse) => {
          this.groupeId.set(reponse.groupeId);
          this.groupeNom.set(reponse.groupeNom);
        },
        error: (erreur: unknown) =>
          this.erreur.set(
            messageErreurApi(erreur, 'L’invitation n’a pas pu être acceptée.'),
          ),
      });
  }
}
