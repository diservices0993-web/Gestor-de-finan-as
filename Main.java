package financas;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

/** Interface de consola do gestor de finanças pessoais. */
public class Main {
    private static final Locale PT = Locale.forLanguageTag("pt-PT");
    private static final NumberFormat EUR = NumberFormat.getCurrencyInstance(PT);
    private static final DateTimeFormatter DATA_PT = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final List<String> CAT_DESPESA =
            List.of("Alimentação", "Habitação", "Transportes", "Saúde", "Educação", "Lazer", "Outros");
    private static final List<String> CAT_RECEITA = List.of("Salário", "Subsídios", "Extra", "Outros");

    private static final Scanner in = new Scanner(System.in, StandardCharsets.UTF_8);
    private static Repositorio repo;
    private static Gestor gestor;

    public static void main(String[] args) {
        repo = new Repositorio(Path.of(args.length > 0 ? args[0] : "transacoes.csv"));
        try {
            gestor = new Gestor(repo.carregar());
        } catch (IOException e) {
            System.err.println("Não foi possível ler os dados: " + e.getMessage());
            return;
        }
        System.out.println("=== Gestor de Finanças Pessoais ===");
        while (true) {
            System.out.println("""

                    1) Registar receita
                    2) Registar despesa
                    3) Ver saldo do mês
                    4) Listar movimentos do mês
                    5) Remover movimento
                    0) Sair""");
            switch (ler("Opção: ").trim()) {
                case "1" -> registar(Tipo.RECEITA);
                case "2" -> registar(Tipo.DESPESA);
                case "3" -> mostrarResumo(lerMes());
                case "4" -> listar(lerMes());
                case "5" -> remover(lerMes());
                case "0" -> { System.out.println("Até à próxima!"); return; }
                default -> System.out.println("Opção inválida.");
            }
        }
    }

    // ---------- Ações ----------
    private static void registar(Tipo tipo) {
        String categoria = lerCategoria(tipo == Tipo.RECEITA ? CAT_RECEITA : CAT_DESPESA);
        BigDecimal valor = lerValor();
        LocalDate data = lerData();
        String descricao = ler("Descrição (opcional): ");
        try {
            gestor.adicionar(new Transacao(data, tipo, categoria, descricao, valor));
            guardar();
            System.out.printf("%s de %s registada.%n", tipo.nome(), EUR.format(valor));
        } catch (IllegalArgumentException e) {
            System.out.println("Não foi possível registar: " + e.getMessage());
        }
    }

    private static void mostrarResumo(YearMonth mes) {
        BigDecimal receitas = gestor.total(mes, Tipo.RECEITA);
        BigDecimal despesas = gestor.total(mes, Tipo.DESPESA);
        BigDecimal saldo = gestor.saldo(mes);
        System.out.printf("%n=== %s ===%n", nomeMes(mes));
        System.out.printf("Receitas: %14s%n", EUR.format(receitas));
        System.out.printf("Despesas: %14s%n", EUR.format(despesas));
        System.out.printf("Saldo:    %14s  %s%n", EUR.format(saldo), saldo.signum() < 0 ? "(negativo)" : "");
        for (Tipo tipo : Tipo.values()) {
            Map<String, BigDecimal> cats = gestor.porCategoria(mes, tipo);
            if (cats.isEmpty()) continue;
            BigDecimal total = tipo == Tipo.RECEITA ? receitas : despesas;
            System.out.printf("%n%ss por categoria:%n", tipo.nome());
            cats.forEach((c, v) -> System.out.printf("  %-14s %14s  %5s%%%n", c, EUR.format(v),
                    String.format(PT, "%.1f", v.multiply(BigDecimal.valueOf(100)).divide(total, 1, RoundingMode.HALF_UP))));
        }
        if (receitas.signum() == 0 && despesas.signum() == 0) System.out.println("Sem movimentos neste mês.");
    }

    private static void listar(YearMonth mes) {
        List<Transacao> lista = gestor.doMes(mes);
        System.out.printf("%n=== Movimentos de %s ===%n", nomeMes(mes));
        if (lista.isEmpty()) { System.out.println("Sem movimentos neste mês."); return; }
        for (int i = 0; i < lista.size(); i++) {
            Transacao t = lista.get(i);
            System.out.printf("%2d) %s  %-8s %-14s %s%14s%s%n", i + 1, t.data().format(DATA_PT), t.tipo().nome(),
                    t.categoria(), t.tipo() == Tipo.DESPESA ? "-" : "+", EUR.format(t.valor()),
                    t.descricao().isEmpty() ? "" : "  " + t.descricao());
        }
    }

    private static void remover(YearMonth mes) {
        List<Transacao> lista = gestor.doMes(mes);
        if (lista.isEmpty()) { System.out.println("Sem movimentos neste mês."); return; }
        listar(mes);
        String r = ler("Número do movimento a remover (Enter para cancelar): ").trim();
        if (r.isEmpty()) return;
        try {
            int n = Integer.parseInt(r);
            if (n < 1 || n > lista.size()) throw new NumberFormatException();
            gestor.remover(lista.get(n - 1));
            guardar();
            System.out.println("Movimento removido.");
        } catch (NumberFormatException e) {
            System.out.println("Número inválido.");
        }
    }

    // ---------- Leitura de dados com validação ----------
    private static String lerCategoria(List<String> sugestoes) {
        System.out.println("Categorias:");
        for (int i = 0; i < sugestoes.size(); i++) System.out.printf("  %d) %s%n", i + 1, sugestoes.get(i));
        while (true) {
            String r = ler("Número ou nome da categoria: ").trim();
            if (r.matches("\\d+")) {
                int n = Integer.parseInt(r);
                if (n >= 1 && n <= sugestoes.size()) return sugestoes.get(n - 1);
                System.out.println("Número fora da lista.");
            } else if (!r.isEmpty()) {
                return r;
            }
        }
    }

    private static BigDecimal lerValor() {
        while (true) {
            BigDecimal v = analisarValor(ler("Valor (€): "));
            if (v != null) return v;
            System.out.println("Valor inválido. Escreve um número maior que zero, por exemplo 12,50.");
        }
    }

    private static LocalDate lerData() {
        while (true) {
            String r = ler("Data (dd/mm/aaaa ou aaaa-mm-dd, Enter = hoje): ").trim();
            if (r.isEmpty()) return LocalDate.now();
            try {
                return analisarData(r);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida.");
            }
        }
    }

    private static YearMonth lerMes() {
        while (true) {
            String r = ler("Mês (mm/aaaa ou aaaa-mm, Enter = mês atual): ").trim();
            if (r.isEmpty()) return YearMonth.now();
            try {
                return r.contains("/") ? YearMonth.parse(r, DateTimeFormatter.ofPattern("MM/yyyy")) : YearMonth.parse(r);
            } catch (DateTimeParseException e) {
                System.out.println("Mês inválido.");
            }
        }
    }

    // ---------- Conversão de texto (visível aos testes) ----------
    /** Aceita dd/mm/aaaa ou aaaa-mm-dd. Datas que não existem (como 31/02) são recusadas. */
    static LocalDate analisarData(String texto) {
        String r = texto.trim();
        return r.contains("/") ? LocalDate.parse(r, DATA_PT) : LocalDate.parse(r);
    }

    /** Aceita 12,50  12.50  1.500,50  5 €. Devolve null se não for um valor maior que zero. */
    static BigDecimal analisarValor(String texto) {
        String r = texto.replace("€", "").replace(" ", "");
        if (r.contains(",")) r = r.replace(".", "").replace(',', '.'); // 1.500,50 -> 1500.50
        try {
            BigDecimal v = new BigDecimal(r);
            return v.signum() > 0 ? v.setScale(2, RoundingMode.HALF_UP) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // ---------- Auxiliares ----------
    private static String ler(String pergunta) {
        System.out.print(pergunta);
        if (!in.hasNextLine()) { System.out.println(); System.exit(0); } // fim da entrada
        return in.nextLine();
    }

    private static void guardar() {
        try {
            repo.guardar(gestor.todas());
        } catch (IOException e) {
            System.out.println("Atenção: não foi possível guardar os dados: " + e.getMessage());
        }
    }

    private static String nomeMes(YearMonth m) {
        String nome = m.getMonth().getDisplayName(TextStyle.FULL, PT);
        return Character.toUpperCase(nome.charAt(0)) + nome.substring(1) + " de " + m.getYear();
    }
}
