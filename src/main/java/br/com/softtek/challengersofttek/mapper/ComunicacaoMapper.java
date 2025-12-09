package br.com.softtek.challengersofttek.mapper;

import br.com.softtek.challengersofttek.dto.comunicacao.ComunicacaoRequestDTO;
import br.com.softtek.challengersofttek.dto.comunicacao.ComunicacaoResponseDTO;
import br.com.softtek.challengersofttek.model.ComunicacaoModel;

import java.util.List;

import static br.com.softtek.challengersofttek.helpers.AvaliacaoRules.*;

public class ComunicacaoMapper {

    public static ComunicacaoModel toModel(ComunicacaoRequestDTO dto) {
        if (dto == null) return null;
        ComunicacaoModel m = new ComunicacaoModel();
        m.setOrientacoesClaras(dto.getOrientacoesClaras());
        m.setComunicacaoAberta(dto.getComunicacaoAberta());
        m.setInformacoesEficientes(dto.getInformacoesEficientes());
        m.setClarezaMetas(dto.getClarezaMetas());
        return m;
    }

    public static ComunicacaoResponseDTO toResponse(ComunicacaoModel model) {
        if (model == null) return null;

        double med = media(List.of(
                model.getOrientacoesClaras(),
                model.getComunicacaoAberta(),
                model.getInformacoesEficientes(),
                model.getClarezaMetas()
        ));
        String classificacao = classificar(med);

        return new ComunicacaoResponseDTO(
                model.getId(),
                model.getOrientacoesClaras(),
                model.getComunicacaoAberta(),
                model.getInformacoesEficientes(),
                model.getClarezaMetas(),
                round2(med),
                classificacao,
                model.getUsuarioAnonimoId(),
                model.getCreatedAt(),
                model.getUpdatedAt()
        );
    }

    public static void updateModel(ComunicacaoModel model, ComunicacaoRequestDTO dto) {
        if (dto == null || model == null) return;
        model.setOrientacoesClaras(dto.getOrientacoesClaras());
        model.setComunicacaoAberta(dto.getComunicacaoAberta());
        model.setInformacoesEficientes(dto.getInformacoesEficientes());
        model.setClarezaMetas(dto.getClarezaMetas());
    }
}
