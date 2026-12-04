import { provideRouter } from '@angular/router';
import { TestBed } from '@angular/core/testing';
import { describe, expect, it } from 'vitest';
import { CarteDepense } from './carte-depense';

describe('CarteDepense', () => {
  it('affiche le montant formaté et émet la demande de suppression', () => {
    TestBed.configureTestingModule({
      imports: [CarteDepense],
      providers: [provideRouter([])]
    });
    const fixture = TestBed.createComponent(CarteDepense);
    const depense = {
      id: 8,
      titre: 'Repas partagé',
      montant: 36.6,
      date: '2026-01-15',
      payeurId: 2,
      payeurNom: 'Lina',
      groupeId: 5,
      participantsIds: [2, 3]
    };
    fixture.componentRef.setInput('depense', depense);
    fixture.componentRef.setInput('devise', 'EUR');
    fixture.detectChanges();

    let depenseSupprimee: number | undefined;
    fixture.componentInstance.supprimer.subscribe((depenseEmise) => {
      depenseSupprimee = depenseEmise.id;
    });
    const bouton = fixture.nativeElement.querySelector('button') as HTMLButtonElement;
    bouton.click();

    expect(fixture.nativeElement.textContent).toContain('36,60');
    expect(depenseSupprimee).toBe(8);
  });
});
