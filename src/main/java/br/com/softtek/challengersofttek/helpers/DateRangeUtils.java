package br.com.softtek.challengersofttek.helpers;

import java.time.*;

public final class DateRangeUtils {
    private DateRangeUtils() {}

    public static Instant inicioDoMes(int ano, int mes, ZoneId zone) {
        return YearMonth.of(ano, mes).atDay(1).atStartOfDay(zone).toInstant();
    }

    public static Instant fimDoMesExclusivo(int ano, int mes, ZoneId zone) {
        return YearMonth.of(ano, mes).plusMonths(1).atDay(1).atStartOfDay(zone).toInstant();
    }

    public static int diasNoMes(int ano, int mes) {
        return YearMonth.of(ano, mes).lengthOfMonth();
    }
}
