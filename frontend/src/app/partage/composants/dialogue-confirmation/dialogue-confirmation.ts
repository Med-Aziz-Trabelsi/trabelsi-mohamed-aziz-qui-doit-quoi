import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-dialogue-confirmation',
  standalone: true,
  templateUrl: './dialogue-confirmation.html',
  styleUrl: './dialogue-confirmation.scss',
})
export class DialogueConfirmation {
  @Input() ouvert = false;
  @Input() titre = 'Confirmer la suppression';
  @Input() message = 'Cette action est irréversible.';
  @Output() confirmer = new EventEmitter<void>();
  @Output() annuler = new EventEmitter<void>();
}
