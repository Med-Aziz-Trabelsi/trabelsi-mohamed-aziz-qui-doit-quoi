import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { describe, expect, it, vi } from 'vitest';
import { GroupeFormulairePage } from './groupe-formulaire-page';

describe('GroupeFormulairePage', () => {
  it('bloque un formulaire invalide puis envoie la création au service', () => {
    TestBed.configureTestingModule({
      imports: [GroupeFormulairePage],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])]
    });
    const fixture = TestBed.createComponent(GroupeFormulairePage);
    const http = TestBed.inject(HttpTestingController);
    const router = TestBed.inject(Router);
    const navigation = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    fixture.detectChanges();

    fixture.componentInstance.soumettre();
    expect(http.match('/api/groupes')).toHaveLength(0);
    expect(fixture.componentInstance.formulaire.controls.nom.touched).toBe(true);

    fixture.componentInstance.formulaire.setValue({
      nom: 'Séjour',
      description: 'Dépenses partagées',
      devise: 'EUR'
    });
    fixture.componentInstance.soumettre();

    const requete = http.expectOne('/api/groupes');
    expect(requete.request.method).toBe('POST');
    expect(requete.request.body).toEqual({
      nom: 'Séjour',
      description: 'Dépenses partagées',
      devise: 'EUR'
    });
    requete.flush({
      id: 12,
      nom: 'Séjour',
      description: 'Dépenses partagées',
      devise: 'EUR',
      dateCreation: '2026-01-15T10:30:00'
    });

    expect(navigation).toHaveBeenCalledWith(['/groupes', 12]);
    http.verify();
  });
});
