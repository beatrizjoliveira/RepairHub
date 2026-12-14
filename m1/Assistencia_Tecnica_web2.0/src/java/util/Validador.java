package util;

import java.sql.Date;
import java.time.LocalDate;

/**
 * Funções simples de validação e conversão, usadas pelas entidades e pelas
 * Actions.
 * Centralizar isso evita repetir o mesmo código em cada classe (coesão).
 */
public class Validador {

    // true quando o texto é nulo ou só tem espaços ("required" do HTML aceita espaços)
    public static boolean vazio(String s) {
        return s == null || s.trim().isEmpty();
    }

    // nunca devolve null: tira espaços e troca null por ""
    public static String limpar(String s) {
        return s == null ? "" : s.trim();
    }

    // deixa só os números (útil para CEP e IMEI digitados com pontos/traços)
    public static String soDigitos(String s) {
        return s == null ? "" : s.replaceAll("\\D", "");
    }

    // true se o texto passa do tamanho máximo da coluna no banco
    public static boolean maiorQue(String s, int max) {
        return s != null && s.length() > max;
    }

    // aceita vírgula ou ponto; lança NumberFormatException se for inválido
    public static double parseDecimal(String s) {
        if (s == null) {
            throw new NumberFormatException("valor ausente");
        }
        double v = Double.parseDouble(s.trim().replace(",", "."));
        if (Double.isNaN(v) || Double.isInfinite(v)) {
            throw new NumberFormatException("valor inválido");
        }
        return v;
    }

    // data no formato yyyy-MM-dd (o que o <input type="date"> envia); vazio é
    // válido (campo opcional)
    public static boolean dataValida(String s) {
        if (vazio(s)) {
            return true;
        }
        try {
            Date.valueOf(s.trim());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    // converte o texto em data; devolve null se estiver vazio
    public static Date parseData(String s) {
        return vazio(s) ? null : Date.valueOf(s.trim());
    }

    // data de hoje
    public static Date hoje() {
        return Date.valueOf(LocalDate.now());
    }

    // data de hoje mais a quantidade de dias informada
    public static Date hojeMais(int dias) {
        return Date.valueOf(LocalDate.now().plusDays(dias));
    }
}
