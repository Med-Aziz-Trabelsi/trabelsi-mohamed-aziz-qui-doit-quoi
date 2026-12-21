import { Component, Input } from '@angular/core';
import { SoldeReponse } from '../../../core/modeles/solde';
import { SoldeLibellePipe } from '../../pipes/solde-libelle.pipe';

@Component({
  selector: 'app-resume-soldes',
  standalone: true,
  imports: [SoldeLibellePipe],
  templateUrl: './resume-soldes.html',
  styleUrl: './resume-soldes.scss',
})
export class ResumeSoldes {
  @Input() soldes: SoldeReponse[] = [];
  @Input() devise = 'EUR';
}
