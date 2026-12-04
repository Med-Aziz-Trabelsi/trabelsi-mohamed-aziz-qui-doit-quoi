export interface DepenseReponse {
  id: number;
  titre: string;
  montant: number;
  date: string;
  payeurId: number;
  payeurNom: string;
  groupeId: number;
  participantsIds: number[];
}

export interface DepenseRequete {
  titre: string;
  montant: number;
  date: string;
  payeurId: number;
  groupeId: number;
  participantsIds: number[];
}
