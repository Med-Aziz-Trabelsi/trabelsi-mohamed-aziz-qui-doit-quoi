package com.trabelsi.quidoitquoi.depot;

import com.trabelsi.quidoitquoi.modele.Membre;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembreDepot extends JpaRepository<Membre, Long> {

    List<Membre> findByGroupe_IdOrderByIdAsc(Long groupeId);

    List<Membre> findByGroupe_IdAndEmailIgnoreCaseOrderByIdAsc(Long groupeId, String email);

    List<Membre> findAllByGroupe_IdInOrderByIdAsc(List<Long> groupesIds);

    List<Membre> findByGroupe_Proprietaire_EmailIgnoreCaseOrderByIdAsc(String email);

    boolean existsByGroupe_IdAndUtilisateur_Id(Long groupeId, Long utilisateurId);
}
