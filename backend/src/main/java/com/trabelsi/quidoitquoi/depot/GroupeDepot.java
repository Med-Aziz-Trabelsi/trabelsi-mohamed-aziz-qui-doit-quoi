package com.trabelsi.quidoitquoi.depot;

import com.trabelsi.quidoitquoi.modele.Groupe;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroupeDepot extends JpaRepository<Groupe, Long> {
}
