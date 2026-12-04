package tn.esprit.autoloc.web.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceDto;

@Component
public class AgenceMapper {

    public AgenceDto toDto(Agence agence) {
        if (agence == null) {
            return null;
        }
        return new AgenceDto(
                agence.getIdAgence(),
                agence.getNom(),
                agence.getVille(),
                agence.getAdresse(),
                agence.getTelephone(),
                agence.getEffectif()
        );
    }

    public Agence toEntity(AgenceDto dto) {
        if (dto == null) {
            return null;
        }
        Agence agence = new Agence();
        agence.setIdAgence(dto.getIdAgence());
        agence.setNom(dto.getNom());
        agence.setVille(dto.getVille());
        agence.setAdresse(dto.getAdresse());
        agence.setTelephone(dto.getTelephone());
        agence.setEffectif(dto.getEffectif());
        return agence;
    }
}
