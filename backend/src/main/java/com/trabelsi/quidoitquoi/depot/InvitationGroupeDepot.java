package com.trabelsi.quidoitquoi.depot;

import com.trabelsi.quidoitquoi.modele.InvitationGroupe;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InvitationGroupeDepot extends JpaRepository<InvitationGroupe, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select invitation from InvitationGroupe invitation where invitation.empreinte = :empreinte")
    Optional<InvitationGroupe> trouverPourMiseAJour(@Param("empreinte") String empreinte);

    void deleteAllByGroupe_IdAndUtilisateurInvite_IdAndAccepteeLeIsNull(
            Long groupeId, Long utilisateurInviteId);
}
