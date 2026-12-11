import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { MessageReponse } from '../modeles/authentification';
import {
  ReponseAcceptationInvitation,
  RequeteInvitationGroupe,
} from '../modeles/invitation-groupe';

@Injectable({ providedIn: 'root' })
export class InvitationGroupeService {
  private readonly http = inject(HttpClient);

  inviter(groupeId: number, requete: RequeteInvitationGroupe): Observable<MessageReponse> {
    return this.http.post<MessageReponse>(
      `/api/groupes/${groupeId}/invitations`,
      requete
    );
  }

  accepter(jeton: string): Observable<ReponseAcceptationInvitation> {
    return this.http.post<ReponseAcceptationInvitation>('/api/invitations/acceptation', {
      jeton,
    });
  }
}
