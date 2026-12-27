package financas;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/** Testes simples, sem bibliotecas externas. Executar: java -cp out financas.Testes */
public class Testes {
    private static int ok = 0;

    public static void main(String[] args) throws IOException {
        YearMonth dez = YearMonth.of(2026, 12), nov = YearMonth.of(2026, 11);
        Gestor g = new Gestor(List.of(
                t("2026-12-01", Tipo.RECEITA, "Salário", "1500.00"),
                t("2026-12-05", Tipo.DESPESA, "Habitação", "400.00"),
                t("2026-12-10", Tipo.DESPESA, "Alimentação", "120.50"),
                t("2026-12-15", Tipo.DESPESA, "Alimentação", "79.50"),
                t("2026-11-20", Tipo.DESPESA, "Lazer", "50.00")));

        igual(0, new BigDecimal("1500.00").compareTo(g.total(dez, Tipo.RECEITA)), "total receitas");
        igual(0, new BigDecimal("600.00").compareTo(g.total(dez, Tipo.DESPESA)), "total despesas");
        igual(0, new BigDecimal("900.00").compareTo(g.saldo(dez)), "saldo do mês");
        igual(0, new BigDecimal("-50.00").compareTo(g.saldo(nov)), "saldo negativo");
        igual(4, g.doMes(dez).size(), "movimentos filtrados por mês");

        Map<String, BigDecimal> cats = g.porCategoria(dez, Tipo.DESPESA);
        igual("Habitação", cats.keySet().iterator().next(), "categorias ordenadas (maior primeiro)");
        igual(0, new BigDecimal("200.00").compareTo(cats.get("Alimentação")), "soma por categoria");
        igual(0, BigDecimal.ZERO.compareTo(g.saldo(YearMonth.of(2020, 1))), "mês sem movimentos");

        Transacao extra = t("2026-12-20", Tipo.RECEITA, "Extra", "10.00");
        g.adicionar(extra);
        igual(0, new BigDecimal("910.00").compareTo(g.saldo(dez)), "adicionar altera o saldo");
        igual(true, g.remover(extra), "remover devolve verdadeiro");
        igual(0, new BigDecimal("900.00").compareTo(g.saldo(dez)), "remover repõe o saldo");

        falha(() -> t("2026-12-01", Tipo.DESPESA, "Lazer", "0"), "valor zero é rejeitado");
        falha(() -> t("2026-12-01", Tipo.DESPESA, "Lazer", "-5"), "valor negativo é rejeitado");
        falha(() -> t("2026-12-01", Tipo.DESPESA, "  ", "5"), "categoria vazia é rejeitada");
        igual(0, new BigDecimal("3.46").compareTo(t("2026-12-01", Tipo.DESPESA, "Lazer", "3.456").valor()), "arredondamento a 2 casas");

        Path tmp = Files.createTempFile("financas", ".csv");
        Repositorio repo = new Repositorio(tmp);
        List<Transacao> originais = List.of(new Transacao(LocalDate.parse("2026-12-03"), Tipo.DESPESA,
                "Saúde", "Consulta; farmácia", new BigDecimal("32.40")));
        repo.guardar(originais);
        List<Transacao> lidas = repo.carregar();
        igual("Consulta, farmácia", lidas.get(0).descricao(), "';' na descrição não parte o ficheiro");
        igual(0, new BigDecimal("32.40").compareTo(lidas.get(0).valor()), "guardar e carregar mantém o valor");
        Files.delete(tmp);
        igual(0, new Repositorio(tmp).carregar().size(), "ficheiro inexistente dá lista vazia");

        // ---- leitura de datas e valores (Main) ----
        igual(LocalDate.of(2026, 12, 15), Main.analisarData("15/12/2026"), "data dd/mm/aaaa");
        igual(LocalDate.of(2026, 12, 15), Main.analisarData("2026-12-15"), "data aaaa-mm-dd");
        igual(LocalDate.of(2028, 2, 29), Main.analisarData("29/02/2028"), "29 de fevereiro em ano bissexto");
        erroData("31/02/2026", "31/02 é recusado");
        erroData("29/02/2027", "29/02 em ano não bissexto é recusado");
        erroData("2026-02-31", "2026-02-31 é recusado");
        erroData("32/12/2026", "dia 32 é recusado");
        igual(new BigDecimal("12.50"), Main.analisarValor("12,50"), "valor com vírgula");
        igual(new BigDecimal("12.50"), Main.analisarValor("12.5"), "valor com ponto");
        igual(new BigDecimal("1500.50"), Main.analisarValor("1.500,50"), "milhares com ponto e cêntimos com vírgula");
        igual(new BigDecimal("5.00"), Main.analisarValor(" 5 € "), "valor com euro e espaços");
        nulo(Main.analisarValor("0"), "valor zero é recusado");
        nulo(Main.analisarValor("-5"), "valor negativo é recusado");
        nulo(Main.analisarValor("abc"), "texto não é valor");

        System.out.println("\n" + ok + " verificações passaram.");
    }

    private static void nulo(Object obtido, String nome) {
        if (obtido != null) throw new AssertionError("FALHOU: " + nome + " (obtido " + obtido + ")");
        ok++;
        System.out.println("OK   " + nome);
    }

    private static void erroData(String texto, String nome) {
        try { Main.analisarData(texto); } catch (java.time.format.DateTimeParseException e) { ok++; System.out.println("OK   " + nome); return; }
        throw new AssertionError("FALHOU: " + nome);
    }

    private static Transacao t(String data, Tipo tipo, String cat, String valor) {
        return new Transacao(LocalDate.parse(data), tipo, cat, "", new BigDecimal(valor));
    }

    private static void igual(Object esperado, Object obtido, String nome) {
        if (!esperado.equals(obtido)) throw new AssertionError("FALHOU: " + nome + " (esperado " + esperado + ", obtido " + obtido + ")");
        ok++;
        System.out.println("OK   " + nome);
    }

    private static void falha(Runnable r, String nome) {
        try { r.run(); } catch (IllegalArgumentException e) { ok++; System.out.println("OK   " + nome); return; }
        throw new AssertionError("FALHOU: " + nome);
    }
}
