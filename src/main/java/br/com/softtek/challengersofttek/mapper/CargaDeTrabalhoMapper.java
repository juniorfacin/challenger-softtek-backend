package br.com.softtek.challengersofttek.mapper;

import br.com.softtek.challengersofttek.dto.cargaDeTrabalho.CargaDeTrabalhoRequestDTO;
import br.com.softtek.challengersofttek.dto.cargaDeTrabalho.CargaDeTrabalhoResponseDTO;
import br.com.softtek.challengersofttek.model.CargaDeTrabalhoModel;

public class CargaDeTrabalhoMapper {

    public static CargaDeTrabalhoModel toModel(CargaDeTrabalhoRequestDTO dto) {
        if (dto == null) return null;
        CargaDeTrabalhoModel m = new CargaDeTrabalhoModel();
        m.setAvaliacaoCarga(dto.getAvaliacaoCarga());
        m.setImpactoQualidadeVida(dto.getImpactoQualidadeVida());
        m.setHorasExtras(dto.getHorasExtras());
        return m;
    }

    public static CargaDeTrabalhoResponseDTO toResponse(CargaDeTrabalhoModel model) {
        if (model == null) return null;
        double media = calcularMedia(model);
        String classificacao = classificar(media);

    return new CargaDeTrabalhoResponseDTO(
        model.getId(),
        model.getAvaliacaoCarga(),
        model.getImpactoQualidadeVida(),
        model.getHorasExtras(),
        round2(media),
        classificacao,
        model.getUsuarioAnonimoId(),
        model.getCreatedAt(),
        model.getUpdatedAt()
    );

    }

    public static void updateModel(CargaDeTrabalhoModel model, CargaDeTrabalhoRequestDTO dto) {
        if (dto == null || model == null) return;
        model.setAvaliacaoCarga(dto.getAvaliacaoCarga());
        model.setImpactoQualidadeVida(dto.getImpactoQualidadeVida());
        model.setHorasExtras(dto.getHorasExtras());
    }

    private static double calcularMedia(CargaDeTrabalhoModel m) {
        int sum = safe(m.getAvaliacaoCarga())
                + safe(m.getImpactoQualidadeVida())
                + safe(m.getHorasExtras());
        return sum / 3.0;
    }

    private static String classificar(double media) {
        if (media < 2.0) return "Atenção";
        if (media < 3.0) return "Zona de Alerta";
        return "Ambiente Saudável";
    }

    private static int safe(Integer v) { return v == null ? 0 : v; }
    private static double round2(double v) { return Math.round(v * 100.0) / 100.0; }
}
