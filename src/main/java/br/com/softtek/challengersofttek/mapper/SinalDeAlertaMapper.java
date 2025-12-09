package br.com.softtek.challengersofttek.mapper;

import br.com.softtek.challengersofttek.dto.sinalDeAlerta.SinalDeAlertaRequestDTO;
import br.com.softtek.challengersofttek.dto.sinalDeAlerta.SinalDeAlertaResponseDTO;
import br.com.softtek.challengersofttek.model.SinalDeAlertaModel;

public class SinalDeAlertaMapper {

    public static SinalDeAlertaModel toModel(SinalDeAlertaRequestDTO dto) {
        if (dto == null) return null;
        SinalDeAlertaModel m = new SinalDeAlertaModel();
        m.setSintoma(dto.getSintoma());
        m.setSaudeMental(dto.getSaudeMental());
        return m;
    }

    public static SinalDeAlertaResponseDTO toResponse(SinalDeAlertaModel model) {
        if (model == null) return null;
        return new SinalDeAlertaResponseDTO(
                model.getId(),
                model.getSintoma(),
                model.getSaudeMental(),
                model.getUsuarioAnonimoId(),
                model.getCreatedAt(),
                model.getUpdatedAt()
        );
    }

    public static void updateModel(SinalDeAlertaModel model, SinalDeAlertaRequestDTO dto) {
        if (dto == null || model == null) return;
        model.setSintoma(dto.getSintoma());
        model.setSaudeMental(dto.getSaudeMental());
    }
}
