package tn.iit.stages.mapper;

import org.springframework.stereotype.Component;

import tn.iit.stages.dto.AvancementDTO;
import tn.iit.stages.dto.AvancementRequest;
import tn.iit.stages.dto.LivrableDTO;
import tn.iit.stages.dto.LivrableRequest;
import tn.iit.stages.dto.ObservationDTO;
import tn.iit.stages.dto.ObservationRequest;
import tn.iit.stages.dto.ReunionDTO;
import tn.iit.stages.dto.ReunionRequest;
import tn.iit.stages.entity.Avancement;
import tn.iit.stages.entity.EtapeStage;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.Reunion;

/** Éléments du suivi d'un stage : avancements, livrables, réunions et observations. */
@Component
public class SuiviMapper {

    public AvancementDTO toDto(Avancement avancement) {
        EtapeStage etape = avancement.getEtape();
        return new AvancementDTO(
                avancement.getId(),
                avancement.getDate(),
                avancement.getDescription(),
                avancement.getPourcentage(),
                etape == null ? null : etape.getId(),
                etape == null ? null : etape.getTitre());
    }

    public LivrableDTO toDto(Livrable livrable) {
        EtapeStage etape = livrable.getEtape();
        return new LivrableDTO(
                livrable.getId(),
                livrable.getTitre(),
                livrable.getLien(),
                livrable.getDescription(),
                livrable.getDateDepot(),
                etape == null ? null : etape.getId(),
                etape == null ? null : etape.getTitre());
    }

    public ReunionDTO toDto(Reunion reunion) {
        return new ReunionDTO(
                reunion.getId(),
                reunion.getDateHeure(),
                reunion.getLieu(),
                reunion.getOrdreDuJour(),
                reunion.getCompteRendu(),
                reunion.getStatut());
    }

    public ObservationDTO toDto(Observation observation) {
        Reunion reunion = observation.getReunion();
        return new ObservationDTO(
                observation.getId(),
                observation.getDate(),
                observation.getType(),
                observation.getContenu(),
                UtilisateurMapper.nomComplet(observation.getAuteur()),
                reunion == null ? null : reunion.getId(),
                reunion == null ? null : reunion.getDateHeure());
    }

    // Les liens (étape, réunion, stage, auteur) sont faits par les services à partir des ids.

    public Avancement toEntity(AvancementRequest requete) {
        Avancement avancement = new Avancement();
        avancement.setDescription(Textes.nettoyer(requete.description()));
        avancement.setPourcentage(requete.pourcentage());
        return avancement;
    }

    public Livrable toEntity(LivrableRequest requete) {
        Livrable livrable = new Livrable();
        livrable.setTitre(Textes.nettoyer(requete.titre()));
        livrable.setLien(Textes.nettoyer(requete.lien()));
        livrable.setDescription(Textes.nettoyer(requete.description()));
        return livrable;
    }

    public Reunion toEntity(ReunionRequest requete) {
        Reunion reunion = new Reunion();
        reunion.setDateHeure(requete.dateHeure());
        reunion.setLieu(Textes.nettoyer(requete.lieu()));
        reunion.setOrdreDuJour(Textes.nettoyer(requete.ordreDuJour()));
        return reunion;
    }

    public Observation toEntity(ObservationRequest requete) {
        Observation observation = new Observation();
        observation.setType(requete.type());
        observation.setContenu(Textes.nettoyer(requete.contenu()));
        return observation;
    }
}
