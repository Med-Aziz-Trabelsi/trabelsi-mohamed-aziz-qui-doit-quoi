import { Component, Input } from '@angular/core';
import { MembreReponse } from '../../../core/modeles/membre';

@Component({
  selector: 'app-pastille-membre',
  standalone: true,
  templateUrl: './pastille-membre.html',
  styleUrl: './pastille-membre.scss',
})
export class PastilleMembre {
  @Input({ required: true }) membre!: MembreReponse;
}
