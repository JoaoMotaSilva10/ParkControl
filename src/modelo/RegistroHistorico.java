package modelo;

import java.time.LocalDateTime;

/** Uma linha do histórico de operações (RN10). */
public class RegistroHistorico {

    private final LocalDateTime dataHora;
    private final TipoOperacao tipo;
    private final String identificacao;
    private final String descricao;

    public RegistroHistorico(LocalDateTime dataHora, TipoOperacao tipo, String identificacao, String descricao) {
        this.dataHora = dataHora;
        this.tipo = tipo;
        this.identificacao = identificacao;
        this.descricao = descricao;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public TipoOperacao getTipo() {
        return tipo;
    }

    public String getIdentificacao() {
        return identificacao;
    }

    public String getDescricao() {
        return descricao;
    }
}
