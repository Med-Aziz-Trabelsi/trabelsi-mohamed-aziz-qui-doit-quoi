import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { GroupeService } from '../../core/services/groupe.service';
import { messageErreurApi } from '../../core/api/message-erreur';
import { GroupeRequete } from '../../core/modeles/groupe';

@Component({
  selector: 'app-groupe-formulaire-page',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './groupe-formulaire-page.html',
  styleUrl: './groupe-formulaire-page.scss'
})
export class GroupeFormulairePage implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly groupeService = inject(GroupeService);

  readonly groupeId = signal<number | null>(null);
  readonly chargement = signal(false);
  readonly enregistrement = signal(false);
  readonly erreur = signal<string | null>(null);

  readonly formulaire = this.fb.nonNullable.group({
    nom: ['', [Validators.required, Validators.maxLength(100)]],
    description: ['', Validators.maxLength(500)],
    devise: ['EUR', [Validators.required, Validators.pattern(/^[A-Z]{3}$/)]]
  });

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) {
      return;
    }

    const groupeId = Number(id);
    this.groupeId.set(groupeId);
    this.chargement.set(true);
    this.groupeService.obtenir(groupeId).subscribe({
      next: (groupe) => {
        this.formulaire.patchValue({
          nom: groupe.nom,
          description: groupe.description ?? '',
          devise: groupe.devise
        });
        this.chargement.set(false);
      },
      error: (erreur: unknown) => {
        this.erreur.set(messageErreurApi(erreur, 'Le chargement du groupe a échoué.'));
        this.chargement.set(false);
      }
    });
  }

  soumettre(): void {
    if (this.formulaire.invalid || this.enregistrement()) {
      this.formulaire.markAllAsTouched();
      return;
    }

    this.enregistrement.set(true);
    this.erreur.set(null);
    const requete: GroupeRequete = this.formulaire.getRawValue();
    const groupeId = this.groupeId();
    const operation = groupeId
      ? this.groupeService.modifier(groupeId, requete)
      : this.groupeService.creer(requete);

    operation.subscribe({
      next: (groupe) => {
        void this.router.navigate(['/groupes', groupe.id]);
      },
      error: (erreur: unknown) => {
        this.erreur.set(messageErreurApi(erreur, 'L’enregistrement du groupe a échoué.'));
        this.enregistrement.set(false);
      }
    });
  }
}
