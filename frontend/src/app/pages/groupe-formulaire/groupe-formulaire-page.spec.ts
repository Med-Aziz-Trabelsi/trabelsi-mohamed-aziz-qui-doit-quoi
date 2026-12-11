import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router, provideRouter } from '@angular/router';
import { describe, expect, it, vi } from 'vitest';
import { GroupeFormulairePage } from './groupe-formulaire-page';

describe('GroupeFormulairePage', () => {
  it('bloque un formulaire invalide puis envoie la création au service', () => {
    TestBed.configureTestingModule({
      imports: [GroupeFormulairePage],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    const fixture = TestBed.createComponent(GroupeFormulairePage);
    const http = TestBed.inject(HttpTestingController);
    const router = TestBed.inject(Router);
    const navigation = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    fixture.detectChanges();

    expect(fixture.componentInstance.formulaire.controls.deviseSelectionnee.value).toBe('USD');
    fixture.componentInstance.soumettre();
    expect(http.match('/api/groupes')).toHaveLength(0);
    expect(fixture.componentInstance.formulaire.controls.nom.touched).toBe(true);

    fixture.componentInstance.formulaire.patchValue({
      nom: 'Séjour',
      description: 'Dépenses partagées',
    });
    fixture.componentInstance.soumettre();

    const requete = http.expectOne('/api/groupes');
    expect(requete.request.method).toBe('POST');
    expect(requete.request.body).toEqual({
      nom: 'Séjour',
      description: 'Dépenses partagées',
      devise: 'USD',
    });
    requete.flush({
      id: 12,
      nom: 'Séjour',
      description: 'Dépenses partagées',
      devise: 'USD',
      dateCreation: '2026-01-15T10:30:00',
    });

    expect(navigation).toHaveBeenCalledWith(['/groupes', 12]);
    http.verify();
  });

  it('valide et normalise un code personnalisé avant de créer le groupe', () => {
    TestBed.configureTestingModule({
      imports: [GroupeFormulairePage],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    const fixture = TestBed.createComponent(GroupeFormulairePage);
    const http = TestBed.inject(HttpTestingController);
    const router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    const page = fixture.componentInstance;
    fixture.detectChanges();

    page.formulaire.controls.nom.setValue('Voyage');
    const selectionDevise = fixture.nativeElement.querySelector(
      '#deviseSelectionnee',
    ) as HTMLSelectElement;
    selectionDevise.value = 'AUTRE';
    selectionDevise.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('#devisePersonnalisee')).not.toBeNull();

    page.formulaire.controls.devisePersonnalisee.setValue('us');
    page.soumettre();
    expect(http.match('/api/groupes')).toHaveLength(0);
    expect(page.formulaire.controls.devisePersonnalisee.invalid).toBe(true);

    page.formulaire.controls.devisePersonnalisee.setValue('usd');
    page.soumettre();

    const requete = http.expectOne('/api/groupes');
    expect(requete.request.body.devise).toBe('USD');
    requete.flush({
      id: 13,
      nom: 'Voyage',
      description: '',
      devise: 'USD',
      dateCreation: '2026-01-15T10:30:00',
    });
    http.verify();
  });

  it('conserve le code personnalisé existant lors de la modification du groupe', () => {
    const navigationSnapshot = {
      snapshot: { paramMap: { get: () => '12' } },
    };
    TestBed.configureTestingModule({
      imports: [GroupeFormulairePage],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: ActivatedRoute, useValue: navigationSnapshot },
      ],
    });
    const fixture = TestBed.createComponent(GroupeFormulairePage);
    const http = TestBed.inject(HttpTestingController);
    const router = TestBed.inject(Router);
    const navigation = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    const page = fixture.componentInstance;
    fixture.detectChanges();

    http.expectOne('/api/groupes/12').flush({
      id: 12,
      nom: 'Ancien groupe',
      description: null,
      devise: 'XYZ',
      dateCreation: '2026-01-15T10:30:00',
    });

    expect(page.formulaire.controls.deviseSelectionnee.value).toBe('AUTRE');
    expect(page.formulaire.controls.devisePersonnalisee.value).toBe('XYZ');
    page.soumettre();

    const requete = http.expectOne('/api/groupes/12');
    expect(requete.request.method).toBe('PUT');
    expect(requete.request.body.devise).toBe('XYZ');
    requete.flush({
      id: 12,
      nom: 'Ancien groupe',
      description: null,
      devise: 'XYZ',
      dateCreation: '2026-01-15T10:30:00',
    });

    expect(navigation).toHaveBeenCalledWith(['/groupes', 12]);
    http.verify();
  });
});
