package financas;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** Um movimento: uma receita ou uma despesa numa data, com categoria e valor positivo. */
public record Transacao(LocalDate data, Tipo tipo, String categoria, String descricao, BigDecimal valor) {

    public Transacao {
        if (data == null || tipo == null) throw new IllegalArgumentException("Data e tipo são obrigatórios.");
        categoria = categoria == null ? "" : categoria.trim();
        if (categoria.isEmpty()) throw new IllegalArgumentException("A categoria não pode estar vazia.");
        descricao = descricao == null ? "" : descricao.trim();
        if (valor == null || valor.signum() <= 0) throw new IllegalArgumentException("O valor tem de ser maior que zero.");
        valor = valor.setScale(2, RoundingMode.HALF_UP);
    }
}
