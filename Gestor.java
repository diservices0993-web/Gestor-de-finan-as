package financas;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Lógica de negócio: registar movimentos e calcular totais e saldo por mês. */
public class Gestor {
    private final List<Transacao> transacoes;

    public Gestor(List<Transacao> iniciais) { this.transacoes = new ArrayList<>(iniciais); }

    public void adicionar(Transacao t) { transacoes.add(t); }

    public boolean remover(Transacao t) { return transacoes.remove(t); }

    public List<Transacao> todas() { return Collections.unmodifiableList(transacoes); }

    /** Movimentos do mês, por ordem de data. */
    public List<Transacao> doMes(YearMonth mes) {
        return transacoes.stream()
                .filter(t -> YearMonth.from(t.data()).equals(mes))
                .sorted(Comparator.comparing(Transacao::data))
                .toList();
    }

    public BigDecimal total(YearMonth mes, Tipo tipo) {
        return doMes(mes).stream().filter(t -> t.tipo() == tipo)
                .map(Transacao::valor).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal saldo(YearMonth mes) {
        return total(mes, Tipo.RECEITA).subtract(total(mes, Tipo.DESPESA));
    }

    /** Total por categoria, da maior para a menor. */
    public Map<String, BigDecimal> porCategoria(YearMonth mes, Tipo tipo) {
        Map<String, BigDecimal> somas = new LinkedHashMap<>();
        for (Transacao t : doMes(mes)) {
            if (t.tipo() == tipo) somas.merge(t.categoria(), t.valor(), BigDecimal::add);
        }
        Map<String, BigDecimal> ordenado = new LinkedHashMap<>();
        somas.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .forEach(e -> ordenado.put(e.getKey(), e.getValue()));
        return ordenado;
    }
}
