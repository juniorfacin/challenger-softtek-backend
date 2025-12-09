package br.com.softtek.challengersofttek.mapper;

import br.com.softtek.challengersofttek.dto.mapeamentoRisco.MapeamentoRiscoRequestDTO;
import br.com.softtek.challengersofttek.dto.mapeamentoRisco.MapeamentoRiscoResponseDTO;
import br.com.softtek.challengersofttek.model.MapeamentoRiscoModel;

public class MapeamentoRiscoMapper {

    public static MapeamentoRiscoModel toModel(MapeamentoRiscoRequestDTO dto) {
        if (dto == null) return null;
        MapeamentoRiscoModel m = new MapeamentoRiscoModel();
        m.setEmojiDoDia(dto.getEmojiDoDia());
        m.setSentimentoHoje(dto.getSentimentoHoje());
        // usuarioAnonimoId é preenchido no service; createdAt/updatedAt via auditoria
        return m;
    }

    public static MapeamentoRiscoResponseDTO toResponse(MapeamentoRiscoModel model) {
        if (model == null) return null;
        return new MapeamentoRiscoResponseDTO(
                model.getId(),
                model.getEmojiDoDia(),
                model.getSentimentoHoje(),
                model.getUsuarioAnonimoId(),
                model.getCreatedAt(),
                model.getUpdatedAt()
        );
    }

    public static void updateModel(MapeamentoRiscoModel model, MapeamentoRiscoRequestDTO dto) {
        if (dto == null || model == null) return;
        model.setEmojiDoDia(dto.getEmojiDoDia());
        model.setSentimentoHoje(dto.getSentimentoHoje());
        // updatedAt é atualizado automaticamente pela auditoria
    }
}
