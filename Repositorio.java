package financas;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Guarda e carrega os movimentos num ficheiro CSV (separador ';'). */
public class Repositorio {
    private final Path ficheiro;

    public Repositorio(Path ficheiro) { this.ficheiro = ficheiro; }

    public List<Transacao> carregar() throws IOException {
        List<Transacao> lista = new ArrayList<>();
        if (!Files.exists(ficheiro)) return lista;
        for (String linha : Files.readAllLines(ficheiro, StandardCharsets.UTF_8)) {
            if (linha.isBlank()) continue;
            String[] p = linha.split(";", 5);
            if (p.length < 5) throw new IOException("Linha inválida no ficheiro de dados: " + linha);
            try {
                lista.add(new Transacao(LocalDate.parse(p[0]), Tipo.valueOf(p[1]), p[2], p[3], new BigDecimal(p[4])));
            } catch (RuntimeException e) {
                throw new IOException("Linha inválida no ficheiro de dados: " + linha, e);
            }
        }
        return lista;
    }

    public void guardar(List<Transacao> transacoes) throws IOException {
        List<String> linhas = new ArrayList<>();
        for (Transacao t : transacoes) {
            linhas.add(String.join(";", t.data().toString(), t.tipo().name(),
                    limpa(t.categoria()), limpa(t.descricao()), t.valor().toPlainString()));
        }
        Files.write(ficheiro, linhas, StandardCharsets.UTF_8);
    }

    /** Evita que ';' ou quebras de linha estraguem o formato do ficheiro. */
    private static String limpa(String s) {
        return s.replace(';', ',').replace('\n', ' ').replace('\r', ' ');
    }
}
