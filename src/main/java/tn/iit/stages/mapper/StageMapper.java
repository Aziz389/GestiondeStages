package tn.iit.stages.mapper;

import org.springframework.stereotype.Component;

import tn.iit.stages.dto.EtapeDTO;
import tn.iit.stages.dto.StageDTO;
import tn.iit.stages.dto.StageDetailDTO;
import tn.iit.stages.dto.StageRequest;
import tn.iit.stages.entity.EtapeStage;
import tn.iit.stages.entity.Stage;

/** L'encadrant d'un stage est celui de l'étudiant : il est affecté à l'étudiant, pas au stage. */
@Component
public class StageMapper {

    public StageDTO toDto(Stage stage) {
        return new StageDTO(
                stage.getId(),
                stage.getSujet(),
                stage.getDateDebut(),
                stage.getDateFin(),
                stage.getStatut(),
                stage.getEtudiant().getId(),
                UtilisateurMapper.nomComplet(stage.getEtudiant()),
                stage.getEntreprise().getId(),
                stage.getEntreprise().getNom(),
                UtilisateurMapper.nomComplet(stage.getEtudiant().getEncadrant()));
    }

    public StageDetailDTO toDetailDto(Stage stage) {
        return new StageDetailDTO(
                stage.getId(),
                stage.getSujet(),
                stage.getDescription(),
                stage.getDateDebut(),
                stage.getDateFin(),
                stage.getTuteurEntreprise(),
                stage.getStatut(),
                stage.getEtudiant().getId(),
                UtilisateurMapper.nomComplet(stage.getEtudiant()),
                stage.getEntreprise().getId(),
                stage.getEntreprise().getNom(),
                UtilisateurMapper.nomComplet(stage.getEtudiant().getEncadrant()),
                stage.getEtapes().stream().map(this::toDto).toList());
    }

    public EtapeDTO toDto(EtapeStage etape) {
        return new EtapeDTO(
                etape.getId(),
                etape.getTitre(),
                etape.getOrdre(),
                etape.getDateLimite(),
                etape.getStatut(),
                etape.getDateValidation(),
                etape.getCommentaireValidation());
    }

    /** Sans l'étudiant ni l'entreprise : le contrôleur passe leurs ids à StageService.create. */
    public Stage toEntity(StageRequest requete) {
        Stage stage = new Stage();
        stage.setSujet(Textes.nettoyer(requete.sujet()));
        stage.setDescription(Textes.nettoyer(requete.description()));
        stage.setDateDebut(requete.dateDebut());
        stage.setDateFin(requete.dateFin());
        stage.setTuteurEntreprise(Textes.nettoyer(requete.tuteurEntreprise()));
        return stage;
    }
}
