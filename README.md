# 💶 Gestor de Finanças Pessoais

Aplicação de consola em Java para registar receitas e despesas por categoria e consultar o saldo de cada mês. Os dados ficam guardados num ficheiro CSV, por isso continuam lá quando voltas a abrir o programa.

## Funcionalidades
- Registar **receitas** e **despesas** com categoria, valor, data e descrição
- Categorias sugeridas (ou escreves uma nova)
- **Saldo do mês**: total de receitas, total de despesas e saldo, com o peso de cada categoria em percentagem
- Listar os movimentos de um mês e **remover** um movimento
- Validação dos dados: valores, datas e meses inválidos são recusados (por exemplo, 31/02 não existe)
- Valores aceites como `12,50`, `12.5` ou `1.500,50`
- Valores formatados em euros, no formato português

## Exemplo de utilização
```
=== Dezembro de 2026 ===
Receitas:     1 500,00 €
Despesas:     1 800,00 €
Saldo:         -300,00 €  (negativo)

Receitas por categoria:
  Salário            1 500,00 €  100,0%

Despesas por categoria:
  Outros             1 200,00 €   66,7%
  Habitação            400,00 €   22,2%
  Alimentação          200,00 €   11,1%
```

## Tecnologias e conceitos
- **Java 17 ou superior**, sem bibliotecas externas
- Programação orientada a objetos: separação em classes (`Transacao`, `Gestor`, `Repositorio`, `Main`)
- `record`, `enum`, `BigDecimal` (cálculos monetários exatos), Streams e `java.time`
- Persistência em ficheiro (CSV, UTF-8)
- Testes automáticos simples (`Testes.java`)

## Estrutura
```
(raiz do repositório)
  Tipo.java         receita ou despesa
  Transacao.java    um movimento (com validação)
  Gestor.java       totais, saldo e categorias por mês
  Repositorio.java  ler e guardar o ficheiro CSV
  Main.java         menu de consola
  Testes.java       testes
```

## Como correr
Precisas do JDK 17+ instalado.

```bash
javac -encoding UTF-8 -d out *.java
java -cp out financas.Main
```
Os dados são guardados em `transacoes.csv`, na pasta onde corres o programa. Para usar outro ficheiro: `java -cp out financas.Main meus-dados.csv`.

**Testes:**
```bash
java -cp out financas.Testes
```

**Acentos no Windows:** se os acentos ou o símbolo € aparecerem trocados, corre antes `chcp 65001` e usa `java -Dstdout.encoding=UTF-8 -cp out financas.Main`.

## Possíveis melhorias
- Interface gráfica (Swing ou JavaFX)
- Orçamento mensal por categoria, com avisos
- Exportar relatórios e gráficos
- Guardar os dados numa base de dados
