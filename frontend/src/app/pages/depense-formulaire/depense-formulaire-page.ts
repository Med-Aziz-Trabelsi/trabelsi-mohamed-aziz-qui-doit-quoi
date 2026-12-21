import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { messageErreurApi } from '../../core/api/message-erreur';
import { DepenseReponse, DepenseRequete } from '../../core/modeles/depense';
import { GroupeReponse } from '../../core/modeles/groupe';
import { MembreReponse } from '../../core/modeles/membre';
import { DepenseService } from '../../core/services/depense.service';
import { GroupeService } from '../../core/services/groupe.service';
import { MembreService } from '../../core/services/membre.service';
import { FormulaireDepense } from '../../partage/composants/formulaire-depense/formulaire-depense';

@Component({
  selector: 'app-depense-formulaire-page',
  standalone: true,
  imports: [FormulaireDepense, RouterLink],
  templateUrl: './depense-formulaire-page.html',
  styleUrl: './depense-formulaire-page.scss',
})
export class DepenseFormulairePage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly groupeService = inject(GroupeService);
  private readonly membreService = inject(MembreService);
  private readonly depenseService = inject(DepenseService);

  readonly groupeId = signal<number | null>(null);
  readonly groupe = signal<GroupeReponse | null>(null);
  readonly membres = signal<MembreReponse[]>([]);
  readonly depense = signal<DepenseReponse | null>(null);
  readonly chargement = signal(true);
  readonly enregistrement = signal(false);
  readonly erreur = signal<string | null>(null);

  retournerAuGroupe(): void {
    const groupeId = this.groupeId();
    void this.router.navigate(groupeId ? ['/groupes', groupeId] : ['/groupes']);
  }

  ngOnInit(): void {
    const depenseId = this.route.snapshot.paramMap.get('id');
    if (depenseId !== null) {
      const id = Number(depenseId);
      if (!Number.isSafeInteger(id) || id < 1) {
        this.erreur.set('L’identifiant de la dépense est invalide.');
        this.chargement.set(false);
        return;
      }

      this.depenseService.obtenir(id).subscribe({
        next: (depense) => {
          this.depense.set(depense);
          this.chargerGroupe(depense.groupeId);
        },
        error: (erreur: unknown) => {
          this.erreur.set(messageErreurApi(erreur, 'Le chargement de la dépense a échoué.'));
          this.chargement.set(false);
        },
      });
      return;
    }

    const groupeId = Number(this.route.snapshot.paramMap.get('groupeId'));
    if (!Number.isSafeInteger(groupeId) || groupeId < 1) {
      this.erreur.set('L’identifiant du groupe est invalide.');
      this.chargement.set(false);
      return;
    }

    this.chargerGroupe(groupeId);
  }

  enregistrer(requete: DepenseRequete): void {
    if (this.enregistrement()) {
      return;
    }

    this.enregistrement.set(true);
    this.erreur.set(null);
    const depenseExistante = this.depense();
    const operation = depenseExistante
      ? this.depenseService.modifier(depenseExistante.id, requete)
      : this.depenseService.creer(requete);

    operation.subscribe({
      next: (depense) => {
        void this.router.navigate(['/groupes', depense.groupeId]);
      },
      error: (erreur: unknown) => {
        this.erreur.set(messageErreurApi(erreur, 'L’enregistrement de la dépense a échoué.'));
        this.enregistrement.set(false);
      },
    });
  }

  private chargerGroupe(groupeId: number): void {
    this.groupeId.set(groupeId);
    this.chargement.set(true);
    forkJoin({
      groupe: this.groupeService.obtenir(groupeId),
      membres: this.membreService.lister(groupeId),
    }).subscribe({
      next: ({ groupe, membres }) => {
        this.groupe.set(groupe);
        this.membres.set(membres);
        this.chargement.set(false);
      },
      error: (erreur: unknown) => {
        this.erreur.set(messageErreurApi(erreur, 'Le chargement des données du groupe a échoué.'));
        this.chargement.set(false);
      },
    });
  }
}
