package br.com.softtek.challengersofttek.mapper;

import br.com.softtek.challengersofttek.dto.relacaoLideranca.RelacaoLiderancaRequestDTO;
import br.com.softtek.challengersofttek.dto.relacaoLideranca.RelacaoLiderancaResponseDTO;
import br.com.softtek.challengersofttek.model.RelacaoLiderancaModel;

import java.util.List;

import static br.com.softtek.challengersofttek.helpers.AvaliacaoRules.*;

public class RelacaoLiderancaMapper {

    public static RelacaoLiderancaModel toModel(RelacaoLiderancaRequestDTO dto) {
        if (dto == null) return null;
        RelacaoLiderancaModel m = new RelacaoLiderancaModel();
        m.setInteresseBemEstar(dto.getInteresseBemEstar());
        m.setDisponivelParaOuvir(dto.getDisponivelParaOuvir());
        m.setConfortoParaReportar(dto.getConfortoParaReportar());
        m.setReconheceEntregas(dto.getReconheceEntregas());
        m.setConfiancaTransparencia(dto.getConfiancaTransparencia());
        return m;
    }

    public static RelacaoLiderancaResponseDTO toResponse(RelacaoLiderancaModel model) {
        if (model == null) return null;

        double med = media(List.of(
                model.getInteresseBemEstar(),
                model.getDisponivelParaOuvir(),
                model.getConfortoParaReportar(),
                model.getReconheceEntregas(),
                model.getConfiancaTransparencia()
        ));
        String classificacao = classificar(med);

        return new RelacaoLiderancaResponseDTO(
                model.getId(),
                model.getInteresseBemEstar(),
                model.getDisponivelParaOuvir(),
                model.getConfortoParaReportar(),
                model.getReconheceEntregas(),
                model.getConfiancaTransparencia(),
                model.getUsuarioAnonimoId(),
                round2(med),
                classificacao,
                model.getCreatedAt(),
                model.getUpdatedAt()
        );
    }

    public static void updateModel(RelacaoLiderancaModel model, RelacaoLiderancaRequestDTO dto) {
        if (model == null || dto == null) return;
        model.setInteresseBemEstar(dto.getInteresseBemEstar());
        model.setDisponivelParaOuvir(dto.getDisponivelParaOuvir());
        model.setConfortoParaReportar(dto.getConfortoParaReportar());
        model.setReconheceEntregas(dto.getReconheceEntregas());
        model.setConfiancaTransparencia(dto.getConfiancaTransparencia());
    }
}
