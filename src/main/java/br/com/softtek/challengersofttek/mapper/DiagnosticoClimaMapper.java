package br.com.softtek.challengersofttek.mapper;

import br.com.softtek.challengersofttek.dto.diagnosticoClima.DiagnosticoClimaRequestDTO;
import br.com.softtek.challengersofttek.dto.diagnosticoClima.DiagnosticoClimaResponseDTO;
import br.com.softtek.challengersofttek.model.DiagnosticoClimaModel;

import java.util.List;

import static br.com.softtek.challengersofttek.helpers.AvaliacaoRules.*;

public class DiagnosticoClimaMapper {

    public static DiagnosticoClimaModel toModel(DiagnosticoClimaRequestDTO dto) {
        if (dto == null) return null;
        DiagnosticoClimaModel m = new DiagnosticoClimaModel();
        m.setRelacionamentoChefe(dto.getRelacionamentoChefe());
        m.setRelacionamentoColegas(dto.getRelacionamentoColegas());
        m.setTratadoComRespeito(dto.getTratadoComRespeito());
        m.setRelacionamentoSaudavel(dto.getRelacionamentoSaudavel());
        m.setLiberdadeExpressao(dto.getLiberdadeExpressao());
        m.setSentirseAcolhido(dto.getSentirseAcolhido());
        m.setEspiritCooperacao(dto.getEspiritCooperacao());
        // usuarioAnonimoId é preenchido no service
        return m;
    }

    public static DiagnosticoClimaResponseDTO toResponse(DiagnosticoClimaModel model) {
        if (model == null) return null;

        double med = media(List.of(
                model.getRelacionamentoChefe(),
                model.getRelacionamentoColegas(),
                model.getTratadoComRespeito(),
                model.getRelacionamentoSaudavel(),
                model.getLiberdadeExpressao(),
                model.getSentirseAcolhido(),
                model.getEspiritCooperacao()
        ));
        String classificacao = classificar(med);

        return new DiagnosticoClimaResponseDTO(
                model.getId(),
                model.getRelacionamentoChefe(),
                model.getRelacionamentoColegas(),
                model.getTratadoComRespeito(),
                model.getRelacionamentoSaudavel(),
                model.getLiberdadeExpressao(),
                model.getSentirseAcolhido(),
                model.getEspiritCooperacao(),
                round2(med),
                classificacao,
                model.getUsuarioAnonimoId(),
                model.getCreatedAt(),
                model.getUpdatedAt()
        );
    }

    public static void updateModel(DiagnosticoClimaModel model, DiagnosticoClimaRequestDTO dto) {
        if (model == null || dto == null) return;
        model.setRelacionamentoChefe(dto.getRelacionamentoChefe());
        model.setRelacionamentoColegas(dto.getRelacionamentoColegas());
        model.setTratadoComRespeito(dto.getTratadoComRespeito());
        model.setRelacionamentoSaudavel(dto.getRelacionamentoSaudavel());
        model.setLiberdadeExpressao(dto.getLiberdadeExpressao());
        model.setSentirseAcolhido(dto.getSentirseAcolhido());
        model.setEspiritCooperacao(dto.getEspiritCooperacao());
        // updatedAt gerenciado automaticamente pela auditoria
    }
}
