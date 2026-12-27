package financas;

/** Tipo de movimento financeiro. */
public enum Tipo {
    RECEITA("Receita"),
    DESPESA("Despesa");

    private final String nome;

    Tipo(String nome) { this.nome = nome; }

    public String nome() { return nome; }
}
