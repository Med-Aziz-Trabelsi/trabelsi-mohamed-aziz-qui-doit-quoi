import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { distinctUntilChanged, forkJoin, map } from 'rxjs';
import { messageErreurApi } from '../../core/api/message-erreur';
import { DepenseReponse } from '../../core/modeles/depense';
import { GroupeReponse } from '../../core/modeles/groupe';
import { MembreReponse } from '../../core/modeles/membre';
import { SoldeReponse } from '../../core/modeles/solde';
import { DepenseService } from '../../core/services/depense.service';
import { GroupeService } from '../../core/services/groupe.service';
import { InvitationGroupeService } from '../../core/services/invitation-groupe.service';
import { MembreService } from '../../core/services/membre.service';
import { CarteDepense } from '../../partage/composants/carte-depense/carte-depense';
import { DialogueConfirmation } from '../../partage/composants/dialogue-confirmation/dialogue-confirmation';
import { PastilleMembre } from '../../partage/composants/pastille-membre/pastille-membre';
import { ResumeSoldes } from '../../partage/composants/resume-soldes/resume-soldes';

type CibleSuppression =
  { type: 'membre'; id: number; nom: string } | { type: 'depense'; id: number; nom: string };

@Component({
  selector: 'app-groupe-detail-page',
  standalone: true,
  imports: [
    CarteDepense,
    DialogueConfirmation,
    PastilleMembre,
    ReactiveFormsModule,
    ResumeSoldes,
    RouterLink,
  ],
  templateUrl: './groupe-detail-page.html',
  styleUrl: './groupe-detail-page.scss',
})
export class GroupeDetailPage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);
  private readonly fb = inject(FormBuilder);
  private readonly groupeService = inject(GroupeService);
  private readonly invitationGroupeService = inject(InvitationGroupeService);
  private readonly membreService = inject(MembreService);
  private readonly depenseService = inject(DepenseService);

  readonly groupeId = signal<number | null>(null);
  readonly groupe = signal<GroupeReponse | null>(null);
  readonly membres = this.membreService.membresTries;
  readonly depenses = this.depenseService.depensesTriees;
  readonly soldes = signal<SoldeReponse[]>([]);
  readonly chargement = signal(true);
  readonly erreur = signal<string | null>(null);
  readonly formulaireMembreOuvert = signal(false);
  readonly formulaireInvitationOuvert = signal(false);
  readonly membreEdite = signal<MembreReponse | null>(null);
  readonly enregistrementMembre = signal(false);
  readonly envoiInvitation = signal(false);
  readonly erreurInvitation = signal<string | null>(null);
  readonly succesInvitation = signal<string | null>(null);
  readonly cibleSuppression = signal<CibleSuppression | null>(null);

  readonly titreSuppression = computed(() => {
    const cible = this.cibleSuppression();
    return cible?.type === 'membre' ? `Supprimer ${cible.nom} ?` : 'Supprimer cette dépense ?';
  });

  readonly messageSuppression = computed(() => {
    return this.cibleSuppression()?.type === 'membre'
      ? 'Ce membre ne peut être supprimé que s’il ne participe à aucune dépense.'
      : 'Cette dépense sera supprimée définitivement.';
  });

  readonly formulaireMembre = this.fb.nonNullable.group({
    nom: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(254)]],
  });
  readonly formulaireInvitation = this.fb.nonNullable.group({
    nomUtilisateur: [
      '',
      [
        Validators.required,
        Validators.minLength(3),
        Validators.maxLength(30),
        Validators.pattern(/^[a-zA-Z0-9][a-zA-Z0-9._-]*$/),
      ],
    ],
  });

  ngOnInit(): void {
    this.route.paramMap
      .pipe(
        map((parametres) => Number(parametres.get('id'))),
        distinctUntilChanged(),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe((id) => {
        if (!Number.isSafeInteger(id) || id < 1) {
          this.groupe.set(null);
          this.erreur.set('L’identifiant du groupe est invalide.');
          this.chargement.set(false);
          return;
        }

        this.groupeId.set(id);
        this.chargerDonnees(id);
      });
  }

  ouvrirCreationMembre(): void {
    this.membreEdite.set(null);
    this.formulaireMembre.reset({ nom: '', email: '' });
    this.erreur.set(null);
    this.formulaireMembreOuvert.set(true);
  }

  ouvrirInvitation(): void {
    this.formulaireInvitation.reset({ nomUtilisateur: '' });
    this.erreurInvitation.set(null);
    this.succesInvitation.set(null);
    this.formulaireInvitationOuvert.set(true);
  }

  envoyerInvitation(): void {
    if (this.formulaireInvitation.invalid || this.envoiInvitation()) {
      this.formulaireInvitation.markAllAsTouched();
      return;
    }

    const groupeId = this.groupeId();
    if (groupeId === null) {
      this.erreurInvitation.set('Le groupe demandé est introuvable.');
      return;
    }

    this.erreurInvitation.set(null);
    this.succesInvitation.set(null);
    this.envoiInvitation.set(true);
    this.invitationGroupeService
      .inviter(groupeId, {
        nomUtilisateur: this.formulaireInvitation.controls.nomUtilisateur.value.trim(),
      })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (reponse) => {
          this.succesInvitation.set(reponse.message);
          this.formulaireInvitation.reset({ nomUtilisateur: '' });
          this.formulaireInvitationOuvert.set(false);
          this.envoiInvitation.set(false);
        },
        error: (erreur: unknown) => {
          this.erreurInvitation.set(
            messageErreurApi(erreur, 'L’invitation n’a pas pu être envoyée.'),
          );
          this.envoiInvitation.set(false);
        },
      });
  }

  ouvrirModificationMembre(membre: MembreReponse): void {
    this.membreEdite.set(membre);
    this.formulaireMembre.reset({ nom: membre.nom, email: membre.email });
    this.erreur.set(null);
    this.formulaireMembreOuvert.set(true);
  }

  enregistrerMembre(): void {
    if (this.formulaireMembre.invalid || this.enregistrementMembre()) {
      this.formulaireMembre.markAllAsTouched();
      return;
    }

    const groupeId = this.groupeId();
    if (groupeId === null) {
      this.erreur.set('Le groupe demandé est introuvable.');
      return;
    }

    const requete = { ...this.formulaireMembre.getRawValue(), groupeId };
    const membre = this.membreEdite();
    const operation = membre
      ? this.membreService.modifier(membre.id, requete)
      : this.membreService.creer(requete);

    this.enregistrementMembre.set(true);
    this.erreur.set(null);
    operation.subscribe({
      next: () => {
        this.formulaireMembreOuvert.set(false);
        this.membreEdite.set(null);
        this.enregistrementMembre.set(false);
        this.chargerDonnees(groupeId);
      },
      error: (erreur: unknown) => {
        this.erreur.set(messageErreurApi(erreur, 'L’enregistrement du membre a échoué.'));
        this.enregistrementMembre.set(false);
      },
    });
  }

  demanderSuppressionMembre(membre: MembreReponse): void {
    this.cibleSuppression.set({ type: 'membre', id: membre.id, nom: membre.nom });
  }

  demanderSuppressionDepense(depense: DepenseReponse): void {
    this.cibleSuppression.set({ type: 'depense', id: depense.id, nom: depense.titre });
  }

  confirmerSuppression(): void {
    const cible = this.cibleSuppression();
    const groupeId = this.groupeId();
    if (!cible || groupeId === null) {
      return;
    }

    const operation =
      cible.type === 'membre'
        ? this.membreService.supprimer(cible.id)
        : this.depenseService.supprimer(cible.id);

    this.erreur.set(null);
    operation.subscribe({
      next: () => {
        this.cibleSuppression.set(null);
        this.chargerDonnees(groupeId);
      },
      error: (erreur: unknown) => {
        this.erreur.set(
          messageErreurApi(
            erreur,
            cible.type === 'membre'
              ? 'La suppression du membre a échoué.'
              : 'La suppression de la dépense a échoué.',
          ),
        );
      },
    });
  }

  private chargerDonnees(groupeId: number): void {
    this.groupe.set(null);
    this.chargement.set(true);
    this.erreur.set(null);

    forkJoin({
      groupe: this.groupeService.obtenir(groupeId),
      membres: this.membreService.lister(groupeId),
      depenses: this.depenseService.lister(groupeId),
      soldes: this.groupeService.soldes(groupeId),
    }).subscribe({
      next: ({ groupe, soldes }) => {
        if (this.groupeId() !== groupeId) {
          return;
        }

        this.groupe.set(groupe);
        this.soldes.set(soldes);
        this.chargement.set(false);
      },
      error: (erreur: unknown) => {
        if (this.groupeId() !== groupeId) {
          return;
        }

        this.erreur.set(messageErreurApi(erreur, 'Le chargement du groupe a échoué.'));
        this.chargement.set(false);
      },
    });
  }
}
