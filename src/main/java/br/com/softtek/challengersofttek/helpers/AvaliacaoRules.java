package br.com.softtek.challengersofttek.helpers;

import java.util.List;

public final class AvaliacaoRules {
    private AvaliacaoRules() {}

    public static double media(List<Integer> valores) {
        if (valores == null || valores.isEmpty()) return 0.0;
        int sum = 0;
        for (Integer v : valores) sum += safe(v);
        return sum / (double) valores.size();
    }

    public static String classificar(double media) {
        if (media >= 1.0 && media <= 2.4) return "Atenção";
        if (media >= 2.5 && media <= 3.4) return "Zona de Alerta";
        return "Ambiente Saudável";
    }

    public static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    private static int safe(Integer v) { return v == null ? 0 : v; }
}
