import { TestBed } from '@angular/core/testing';
import { describe, expect, it } from 'vitest';
import { MembreReponse } from '../../../core/modeles/membre';
import { DepenseRequete } from '../../../core/modeles/depense';
import { FormulaireDepense } from './formulaire-depense';

describe('FormulaireDepense', () => {
  it('émet une requête typée avec le groupe et les participants sélectionnés', () => {
    TestBed.configureTestingModule({ imports: [FormulaireDepense] });
    const fixture = TestBed.createComponent(FormulaireDepense);
    const membres: MembreReponse[] = [
      { id: 2, nom: 'Lina', email: 'lina@example.test', groupeId: 5, compteLie: false },
    ];
    fixture.componentRef.setInput('groupeId', 5);
    fixture.componentRef.setInput('membres', membres);
    fixture.detectChanges();

    const requetes: DepenseRequete[] = [];
    fixture.componentInstance.enregistrer.subscribe((requete) => requetes.push(requete));
    fixture.componentInstance.formulaire.setValue({
      titre: 'Repas',
      montant: 24.5,
      date: '2026-01-15',
      payeurId: 2,
      participantsIds: [2],
    });

    fixture.componentInstance.soumettre();

    expect(requetes).toEqual([
      {
        titre: 'Repas',
        montant: 24.5,
        date: '2026-01-15',
        payeurId: 2,
        groupeId: 5,
        participantsIds: [2],
      },
    ]);
  });

  it('n’émet pas de dépense avec un montant invalide ou sans participant', () => {
    TestBed.configureTestingModule({ imports: [FormulaireDepense] });
    const fixture = TestBed.createComponent(FormulaireDepense);
    fixture.componentRef.setInput('groupeId', 5);
    fixture.componentRef.setInput('erreur', 'La dépense ne peut pas être enregistrée.');
    fixture.detectChanges();
    let emis = false;
    fixture.componentInstance.enregistrer.subscribe(() => {
      emis = true;
    });
    fixture.componentInstance.formulaire.setValue({
      titre: 'Repas',
      montant: 0,
      date: '2026-01-15',
      payeurId: 2,
      participantsIds: [],
    });

    fixture.componentInstance.soumettre();

    expect(emis).toBe(false);
    expect(fixture.componentInstance.formulaire.controls.montant.hasError('montantInvalide')).toBe(
      true,
    );
    expect(
      fixture.componentInstance.formulaire.controls.participantsIds.hasError('participantRequis'),
    ).toBe(true);
    expect(fixture.nativeElement.textContent).toContain('La dépense ne peut pas être enregistrée.');
  });

  it('adapte le pas et la validation du montant à la devise du groupe', () => {
    TestBed.configureTestingModule({ imports: [FormulaireDepense] });
    const fixture = TestBed.createComponent(FormulaireDepense);
    fixture.componentRef.setInput('groupeId', 5);
    fixture.componentRef.setInput('devise', 'TND');
    fixture.detectChanges();

    const montant = fixture.nativeElement.querySelector(
      'input[formControlName="montant"]',
    ) as HTMLInputElement;
    expect(montant.step).toBe('0.001');
    expect(fixture.componentInstance.nombreDecimalesMontant).toBe(3);

    fixture.componentInstance.formulaire.controls.montant.setValue(12.345);
    expect(fixture.componentInstance.formulaire.controls.montant.valid).toBe(true);
  });
});
