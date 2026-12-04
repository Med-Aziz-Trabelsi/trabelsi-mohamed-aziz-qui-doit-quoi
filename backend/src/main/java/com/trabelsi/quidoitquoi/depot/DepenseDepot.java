package com.trabelsi.quidoitquoi.depot;

import com.trabelsi.quidoitquoi.modele.Depense;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepenseDepot extends JpaRepository<Depense, Long> {

    List<Depense> findByGroupe_IdOrderByDateDescIdDesc(Long groupeId);

    boolean existsByPayeur_Id(Long membreId);

    boolean existsByParticipants_Id(Long membreId);
}
