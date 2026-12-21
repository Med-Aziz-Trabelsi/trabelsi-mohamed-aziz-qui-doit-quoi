import { Component, EventEmitter, Input, Output } from '@angular/core';
import { RouterLink } from '@angular/router';
import { GroupeReponse } from '../../../core/modeles/groupe';

@Component({
  selector: 'app-carte-groupe',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './carte-groupe.html',
  styleUrl: './carte-groupe.scss',
})
export class CarteGroupe {
  @Input({ required: true }) groupe!: GroupeReponse;
  @Output() supprimer = new EventEmitter<GroupeReponse>();
}
