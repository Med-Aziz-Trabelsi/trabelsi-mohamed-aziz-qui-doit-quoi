import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthentificationService } from './core/services/authentification.service';

@Component({
  selector: 'app-root',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class Application {
  readonly authentification = inject(AuthentificationService);
  private readonly routeur = inject(Router);

  deconnecter(): void {
    this.authentification.deconnecter();
    void this.routeur.navigate(['/connexion']);
  }
}
