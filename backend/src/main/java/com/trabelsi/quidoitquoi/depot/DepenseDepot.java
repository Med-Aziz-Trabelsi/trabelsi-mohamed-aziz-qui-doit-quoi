package com.trabelsi.quidoitquoi.depot;

import com.trabelsi.quidoitquoi.modele.Depense;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepenseDepot extends JpaRepository<Depense, Long> {

    List<Depense> findByGroupe_IdOrderByDateDescIdDesc(Long groupeId);

    List<Depense> findAllByGroupe_IdInOrderByDateDescIdDesc(List<Long> groupesIds);

    List<Depense> findByGroupe_Proprietaire_EmailIgnoreCaseOrderByDateDescIdDesc(String email);

    boolean existsByPayeur_Id(Long membreId);

    boolean existsByParticipants_Id(Long membreId);
}
