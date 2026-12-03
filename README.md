# Sistema de Gestão de Clube de Vôlei (`Proj_JAVA_Volei`)

Projeto desenvolvido em **Java (POO + JDBC)** com o tema de **Vôlei**, aplicando os principais pilares da Programação Orientada a Objetos integrados a um banco de dados relacional via **JDBC (SQLite)** e uma interface interativa em linha de comando (**CLI**).

---

## Diagrama de Classes UML (Versão Final)

![Diagrama de Classes UML](docs/diagrama_classes.png)

> O código-fonte editável em Mermaid também está disponível em [`docs/diagrama_classes.mmd`](docs/diagrama_classes.mmd).

---

## Conceitos de POO e Tecnologias Aplicadas

| Conceito | Onde foi aplicado |
|---|---|
| **Abstração** | Classe abstrata `Membro` com métodos abstratos `buscar(String)`, `calcularBonus()`, `exibirDetalhes()` e `getTipo()`. |
| **Herança** | Subclasses `Jogador` e `Tecnico` estendem `Membro`, especializando atributos e comportamentos. |
| **Polimorfismo** | Busca polimórfica (`buscar(query)`), cálculo de bônus (`calcularBonus()`), exibição (`exibirDetalhes()`) e persistência em `MembroDAO`. |
| **ENUM** | `Posicao` (`LEVANTADOR`, `OPOSTO`, `PONTEIRO`, `CENTRAL`, `LIBERO`) com método utilitário `fromTexto(String)`. |
| **Composição e Agregação** | `ClubeVolei` compõe `Equipe` (`1 *-- 0..*`) e agrega `Membro`; `Equipe` agrega `Jogador` e `Tecnico`. |
| **Encapsulamento** | Atributos `private`, atributos imutáveis (`final` / `{readOnly}`), getters/setters com validação de domínio e listas retornadas via `Collections.unmodifiableList`. |
| **Construtores** | Sobrecarga de construtores nas classes de domínio (criação de novas entidades sem ID e reconstrução a partir do banco com ID). |
| **Exceções Personalizadas** | Hierarquia própria: `VoleiException` (base), `DadosInvalidosException`, `EntidadeNaoEncontradaException` e `PersistenciaException`. |
| **JDBC + SQL** | `ConnectionFactory`, `MembroDAO` e `EquipeDAO` utilizando `PreparedStatement`, transações (`commit`/`rollback`), chaves estrangeiras e herança relacional (*Joined Table Inheritance*) definida em [`sql/schema.sql`](sql/schema.sql). |

---

## Estrutura do Projeto

```text
Proj_JAVA_Volei/
├── docs/
│   ├── diagrama_classes.png       # Diagrama UML final (com heranca, composicao e enum)
│   └── diagrama_classes.mmd       # Fonte Mermaid do diagrama UML
├── sql/
│   └── schema.sql                 # Script SQL de criacao das tabelas e indices
├── src/
│   ├── main/java/br/com/volei/
│   │   ├── Main.java              # Ponto de entrada
│   │   ├── cli/
│   │   │   └── MenuCLI.java       # Interface CLI (cadastro, listagem, busca, equipes)
│   │   ├── dao/
│   │   │   ├── ConnectionFactory.java
│   │   │   ├── MembroDAO.java     # Persistencia polimorfica (Membro, Jogador, Tecnico)
│   │   │   └── EquipeDAO.java     # Persistencia de Equipes e vinculos
│   │   ├── exception/
│   │   │   ├── VoleiException.java
│   │   │   ├── DadosInvalidosException.java
│   │   │   ├── EntidadeNaoEncontradaException.java
│   │   │   └── PersistenciaException.java
│   │   └── model/
│   │       ├── Membro.java        # Classe abstrata
│   │       ├── Jogador.java       # Subclasse com ENUM Posicao
│   │       ├── Tecnico.java       # Subclasse com novos atributos (CBV, experiencia, titulos)
│   │       ├── Equipe.java        # Composicao dentro de ClubeVolei
│   │       ├── ClubeVolei.java    # Classe agregadora principal
│   │       └── enums/
│   │           └── Posicao.java   # ENUM das posicoes do voleibol
│   └── test/java/br/com/volei/
│       └── VoleiProjetoTest.java  # Testes automatizados JUnit 5 (POO + JDBC)
└── pom.xml
```

---

## Como Executar

### Pré-requisitos
- Java 17 ou superior
- Apache Maven 3.8+

### 1. Executar os testes automatizados (Domínio + JDBC)
```bash
mvn test
```

### 2. Executar a interface CLI interativa
```bash
mvn exec:java
```

Na primeira execução, o sistema cria automaticamente o banco `volei.db` a partir de [`sql/schema.sql`](sql/schema.sql).

---

## Checklist de Entregas

- [x] Commits frequentes e descritivos ao longo das etapas
- [x] Diagrama de classes UML (versão final, com herança, composição e enum)
- [x] Script SQL de criação do banco (`sql/schema.sql`)
- [x] Cadastro e listagem funcionando no banco via JDBC
- [x] Interface CLI com cadastro, listagem e busca
- [x] Subclasse (`Tecnico`) com novos atributos (`licencaCBV`, `anosExperiencia`, `titulosConquistados`) integrada ao banco e à interface
