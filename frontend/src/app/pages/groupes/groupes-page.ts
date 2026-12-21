import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { GroupeService } from '../../core/services/groupe.service';
import { messageErreurApi } from '../../core/api/message-erreur';
import { GroupeReponse } from '../../core/modeles/groupe';
import { CarteGroupe } from '../../partage/composants/carte-groupe/carte-groupe';
import { DialogueConfirmation } from '../../partage/composants/dialogue-confirmation/dialogue-confirmation';

@Component({
  selector: 'app-groupes-page',
  standalone: true,
  imports: [CarteGroupe, DialogueConfirmation, RouterLink],
  templateUrl: './groupes-page.html',
  styleUrl: './groupes-page.scss',
})
export class GroupesPage {
  private readonly groupeService = inject(GroupeService);

  readonly groupes = this.groupeService.groupesTries;
  readonly chargement = signal(true);
  readonly erreur = signal<string | null>(null);
  readonly groupeASupprimer = signal<GroupeReponse | null>(null);

  constructor() {
    this.chargerGroupes();
  }

  confirmerSuppression(): void {
    const groupe = this.groupeASupprimer();
    if (!groupe) {
      return;
    }

    this.erreur.set(null);
    this.groupeService.supprimer(groupe.id).subscribe({
      next: () => this.groupeASupprimer.set(null),
      error: (erreur: unknown) =>
        this.erreur.set(messageErreurApi(erreur, 'La suppression du groupe a échoué.')),
    });
  }

  private chargerGroupes(): void {
    this.groupeService.lister().subscribe({
      next: () => this.chargement.set(false),
      error: (erreur: unknown) => {
        this.erreur.set(messageErreurApi(erreur, 'Le chargement des groupes a échoué.'));
        this.chargement.set(false);
      },
    });
  }
}
