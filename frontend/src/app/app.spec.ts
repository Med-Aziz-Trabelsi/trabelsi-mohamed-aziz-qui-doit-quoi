import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Application } from './app';
import { AuthentificationService } from './core/services/authentification.service';

describe('Application', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Application],
      providers: [provideHttpClient(), provideRouter([])],
    }).compileComponents();
  });

  it('cree le composant racine', () => {
    const fixture = TestBed.createComponent(Application);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it('affiche la marque, la connexion et l’inscription aux visiteurs', async () => {
    const fixture = TestBed.createComponent(Application);
    fixture.detectChanges();
    await fixture.whenStable();
    const compiled = fixture.nativeElement as HTMLElement;

    expect(compiled.querySelector('.marque')?.textContent).toContain('Qui Doit Quoi');
    expect(compiled.querySelector('.marque')?.getAttribute('href')).toBe('/');
    expect(compiled.querySelector('nav a[href="/connexion"]')).not.toBeNull();
    expect(compiled.querySelector('nav a[href="/inscription"]')).not.toBeNull();
  });

  it('conserve la navigation des groupes lorsque la session est active', async () => {
    TestBed.inject(AuthentificationService).installerSession({
      jeton: 'jeton-de-test',
      type: 'Bearer',
      expireDans: 3600,
      utilisateur: { email: 'test@example.test', nomUtilisateur: null, role: 'ADMIN' },
    });
    const fixture = TestBed.createComponent(Application);
    fixture.detectChanges();
    await fixture.whenStable();
    const compiled = fixture.nativeElement as HTMLElement;

    expect(compiled.querySelector('.marque')?.getAttribute('href')).toBe('/groupes');
    expect(compiled.querySelector('nav a[href="/groupes"]')).not.toBeNull();
    expect(compiled.querySelector('nav a[href="/profil"]')?.textContent).toContain('Profil');
    expect(compiled.querySelector('nav a[href="/inscription"]')).toBeNull();
  });
});
