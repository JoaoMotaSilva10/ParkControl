package servico;

import java.math.BigDecimal;
import java.math.RoundingMode;

import modelo.Configuracao;

/** Cálculo do valor simulado da permanência. */
public final class ServicoTarifa {

    private ServicoTarifa() {
    }

    /**
     * Até a tolerância não há cobrança. Depois, cobra-se a primeira hora e um
     * valor por hora adicional iniciada.
     */
    public static BigDecimal calcularPermanencia(Configuracao configuracao, long minutos) {
        if (minutos <= configuracao.getToleranciaMinutos()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        long minutosExcedentes = Math.max(0, minutos - 60);
        long horasAdicionais = (minutosExcedentes + 59) / 60;
        BigDecimal adicional = configuracao.getValorHoraAdicional().multiply(BigDecimal.valueOf(horasAdicionais));
        return configuracao.getValorPrimeiraHora().add(adicional).setScale(2, RoundingMode.HALF_UP);
    }
}
