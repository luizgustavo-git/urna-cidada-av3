# Urna Cidadã

## Simulação Educativa do Voto Eletrônico e Combate à Desinformação em Ano Eleitoral

Projeto de Extensão Curricular do curso de Ciência da Computação do Centro Universitário Jorge Amado (UNIJORGE), desenvolvido na disciplina de Programação Orientada a Objetos (AV3).
Simulador de urna eletrônica em **Java Swing** com persistência em nuvem no **Firebase Cloud Firestore**, acompanhado de um módulo educativo sobre desinformação, fake news e deepfakes.

> Finalidade exclusivamente acadêmica e educativa. Candidatos e partidos fictícios, sem vínculo com legendas ou políticos reais. Sem vínculo com o sistema oficial do Tribunal Superior Eleitoral (TSE).

![Urna Cidadã votando](docs/telas/urna-votando.png)

## Sumário

1. [Integrantes](#1-integrantes)
2. [Sobre o projeto](#2-sobre-o-projeto)
3. [Requisitos do projeto de extensão e como foram atendidos](#3-requisitos-do-projeto-de-extensão-e-como-foram-atendidos)
4. [Funcionalidades](#4-funcionalidades)
5. [Telas](#5-telas)
6. [Como executar](#6-como-executar)
7. [Banco de dados (Firestore)](#7-banco-de-dados-firestore)
8. [Programação Orientada a Objetos](#8-programação-orientada-a-objetos)
9. [Estrutura do projeto](#9-estrutura-do-projeto)
10. [Testes](#10-testes)
11. [Objetivos de Desenvolvimento Sustentável (ODS)](#11-objetivos-de-desenvolvimento-sustentável-ods)
12. [Evolução em relação à versão anterior](#12-evolução-em-relação-à-versão-anterior)
13. [Documentação](#13-documentação)
14. [Limitações](#14-limitações)

## 1. Integrantes

- Luiz Gustavo Alcântara Couto
- Matheus Xavier Dantas
- Ryan Torres
- Carlos Henrique Conceição Santos da Cruz
- Tiago Guimarães Ferreira
- Stephanie Frias França

**Instituição:** Centro Universitário Jorge Amado (UNIJORGE) · **Curso:** Ciência da Computação · **Semestre:** 3º
**Professor orientador:** Nirton Afonso de Oliveira Filho · Salvador – BA · 2026

## 2. Sobre o projeto

2026 é ano de eleições gerais no Brasil. Muitos jovens de 16 a 18 anos vão votar pela primeira vez sem uma compreensão consolidada do processo eleitoral, imersos em ambientes digitais onde circulam conteúdos falsos ou manipulados, inclusive imagens, áudios e vídeos gerados por inteligência artificial (deepfakes).

A proposta une **ensino, pesquisa e extensão**:

- **Ensino:** aplicação de Programação Orientada a Objetos, interface gráfica (Java Swing) e banco de dados NoSQL (Firebase Cloud Firestore).
- **Pesquisa:** levantamento sobre desinformação eleitoral, deepfakes e estratégias de verificação de conteúdo, que fundamenta o módulo educativo.
- **Extensão:** oficina em escola pública parceira, em que estudantes do Ensino Médio usam o simulador e participam de uma roda de conversa sobre processo eleitoral e desinformação.

**Objetivo geral:** promover educação para a cidadania e para a literacia digital junto a estudantes do Ensino Médio, por meio de um simulador educativo de urna eletrônica associado a atividades de conscientização sobre desinformação e conteúdos manipulados por IA em contextos eleitorais.

**Comunidade externa:** turmas de 2º e 3º ano do Ensino Médio de escola(s) pública(s) da região de Salvador – BA, público majoritariamente entre 15 e 18 anos. A ação é **apartidária**: candidatos e partidos da simulação são fictícios.

## 3. Requisitos do projeto de extensão e como foram atendidos

### 3.1 Requisitos técnicos do simulador

| Requisito da proposta | Como foi atendido |
|---|---|
| Linguagem Java | Java 17+, projeto Maven |
| Interface gráfica em Java Swing | Toda a interface é Swing puro, com componentes próprios (tema, cartões, botões, ícones e teclas desenhados em Java2D) |
| Persistência em nuvem no Firebase (Cloud Firestore) | Firebase Admin SDK; coleções `candidatos`, `votos` e `votacoes`; apuração em tempo real por *snapshot listeners* |
| Votação sequencial para dois cargos: um proporcional e um majoritário | **Deputado Federal** (proporcional, 4 dígitos) e depois **Presidente** (majoritário, 2 dígitos), na ordem definida pelo enum `Cargo` |
| Reproduzir a lógica da urna eletrônica brasileira | Mesário libera a urna; teclas **BRANCO**, **CORRIGE** e **CONFIRMA**; nome, partido e foto antes de confirmar; número inexistente gera **voto nulo** ("NÚMERO ERRADO"); branco só sem número digitado; tela **FIM** com som |
| Candidatos fictícios, sem viés político-eleitoral | Candidatos e siglas fictícios; cadastro pela tela de Administração com aviso para usar apenas dados fictícios |
| Aplicar encapsulamento, herança, polimorfismo e abstração | Ver [seção 8](#8-programação-orientada-a-objetos) |
| Código organizado em classes e pacotes coerentes com POO | Pacotes `modelo`, `dados`, `ui` e `testes` (ver [seção 9](#9-estrutura-do-projeto)) |
| Modelagem: casos de uso, classes e dados do Firebase | Diagramas em `docs/` e diagrama de classes atualizado em [`docs/ARQUITETURA.md`](docs/ARQUITETURA.md) |
| Protótipo testado e documentado em repositório no GitHub | Este repositório; testes em `testes/TesteRegras` e `testes/TesteConexaoFirebase` |

### 3.2 Objetivos específicos e metas

| # | Objetivo específico | Meta | Situação |
|---|---|---|---|
| 1 | Desenvolver, em Java com Swing, um simulador de urna com votação sequencial para dois cargos e persistência no Firestore | Protótipo funcional, testado e documentado no GitHub (Desafio 1) | Concluído: protótipo publicado neste repositório |
| 2 | Aplicar encapsulamento, herança, polimorfismo e abstração na arquitetura | Código organizado em classes e pacotes coerentes com POO | Concluído: ver seções 8 e 9 |
| 3 | Elaborar material educativo sobre fake news e deepfakes em linguagem acessível ao adolescente | Ao menos um material de apoio (cartilha, vídeo ou apresentação) | Concluído: aba **Educação e Cidadania** dentro do próprio simulador, com quiz |
| 4 | Realizar oficina presencial em escola parceira com uso do simulador e roda de conversa | Ao menos uma oficina por turma | Simulador preparado para a oficina: modo mesário, apuração ao vivo, zerar apuração e modo demonstração sem internet |
| 5 | Avaliar o impacto da ação junto ao público | Questionário de percepção antes e depois da oficina, tabulado no Relatório Final | A aplicar na oficina; a apuração exporta CSV para apoiar o relatório |

### 3.3 Etapas e procedimentos

1. Formação de grupos de até 5 discentes e definição do escopo técnico (Urna Eletrônica Simplificada).
2. Especificação e modelagem: casos de uso, classes orientadas a objetos e modelagem dos dados no Firebase.
3. Desenvolvimento do simulador com os dois cargos, interface Swing e persistência no Firebase.
4. Elaboração do material educativo sobre fake news e conteúdos gerados por IA.
5. Testes internos e ajustes de usabilidade e de conteúdo.
6. Execução da oficina na escola parceira: apresentação, votação simulada pelos estudantes e roda de conversa.
7. Aplicação do questionário de avaliação de impacto e percepção.
8. Elaboração do Relatório Final (Desafio 3).

### 3.4 Desafios (entregas no Canvas até 30/11)

| Desafio | Entrega |
|---|---|
| **Desafio 1 – Cronograma** | Modelo institucional "Cronograma de Atividades – Extensão (UNIJORGE)": identificação, equipe, etapas e meses de execução |
| **Desafio 2 – Correlação com os ODS** | Memorial relacionando o projeto ao ODS 16 (metas 16.6, 16.7 e 16.10) e ao ODS 4 (meta 4.7). Ver [seção 11](#11-objetivos-de-desenvolvimento-sustentável-ods) |
| **Desafio 3 – Relatório Final** | Introdução, atividades desenvolvidas, resultados, registro fotográfico, percepção dos participantes e considerações finais |

Calendário de referência: Calendário Acadêmico 2026.2 – Extensão Curricular (Graduação Presencial), UNIJORGE.

## 4. Funcionalidades

| Tela | O que faz |
|---|---|
| **Urna** | Mesário libera a urna; votação em Deputado Federal e Presidente; foto, nome, partido e detalhe do candidato; BRANCO, CORRIGE e CONFIRMA; voto nulo com aviso piscando; gravação no Firestore; tela FIM com som. Teclado do computador também funciona (0–9, Enter, Backspace, B). Painel lateral com status do banco, latência e apuração ao vivo. |
| **Apuração** | Totais de votos, válidos, brancos, nulos e eleitores; resultado por cargo com fotos, barras e líder; percentual calculado sobre os votos válidos; exportação em CSV (abre no Excel). |
| **Educação e Cidadania** | Como funciona a urna eletrônica; votos válidos, brancos e nulos; participação cidadã; fake news; deepfakes; como identificar informações falsas; como verificar fontes; 5 passos antes de compartilhar; quiz interativo; relação com os ODS. |
| **Administração** | Cadastro, edição e exclusão de candidatos com foto (gravados no Firestore); envio das fotos da pasta `fotos/` para o banco; informações dos cargos e da conexão; zerar apuração para uma nova oficina. |

Recursos extras:

- **Fotos dos candidatos** salvas dentro do próprio documento no Firestore (imagem reduzida, em base64), sem serviço de hospedagem. A pasta `fotos/` traz retratos ilustrados de personagens fictícios.
- **Sons** sintetizados (tecla, candidato encontrado, confirmação, FIM, erro). Sons próprios podem ser colocados em `sons/` como `.wav`.
- **Modo demonstração:** sem internet ou sem credencial, a urna funciona com os dados na memória.

## 5. Telas

| Votação | Voto nulo |
|---|---|
| ![Votação](docs/telas/urna-votando.png) | ![Voto nulo](docs/telas/urna-voto-nulo.png) |

| Apuração | Educação e Cidadania |
|---|---|
| ![Apuração](docs/telas/apuracao.png) | ![Educação](docs/telas/educacao.png) |

| Quiz | Administração |
|---|---|
| ![Quiz](docs/telas/quiz.png) | ![Administração](docs/telas/administracao.png) |

Retratos ilustrados dos candidatos fictícios:

![Retratos](docs/telas/retratos-candidatos.png)

## 6. Como executar

**Pré-requisitos:** JDK 17 ou superior e Maven (ou VS Code com o Extension Pack for Java).

1. Gere a chave da conta de serviço no Firebase: **Configurações do projeto → Contas de serviço → Gerar nova chave privada**.
2. Coloque o arquivo `.json` na pasta **`credenciais/`**. Alternativa: definir a variável de ambiente `GOOGLE_APPLICATION_CREDENTIALS` com o caminho do arquivo.
3. No Windows, dê dois cliques em **`executar.bat`** (na primeira vez ele compila). Sem internet ou credencial, use **`executar-demo.bat`**.

Pelo terminal:

```bash
mvn clean package
java -jar target/UrnaCidada.jar          # conecta ao Firebase
java -jar target/UrnaCidada.jar --demo   # modo demonstração
```

Pelo VS Code: abra a pasta do projeto e execute a classe `Main.java`.

### Segurança das credenciais

A chave do Firebase **nunca** deve ir para o GitHub. O `.gitignore` bloqueia a pasta `credenciais/` e qualquer arquivo `.json`. Cada ambiente usa a própria chave autorizada.

## 7. Banco de dados (Firestore)

| Coleção | Documento | Campos |
|---|---|---|
| `candidatos` | um por candidato (id `deputado_1234`, `presidente_15`) | `cargo`, `numero`, `nome`, `partido`, `foto`, `descricao`, `estado` (deputado) ou `planoGoverno` (presidente) |
| `votos` | um por voto (2 por eleitor) | `cargo`, `numeroCandidato`, `tipo` (`VALIDO`, `BRANCO`, `NULO`), `dataHora`, `votacaoId` |
| `votacoes` | um por eleitor que concluiu a votação | `status`, `dataHoraInicio`, `dataHoraFim`, `quantidadeVotos` |

- Os votos de um eleitor e o registro da sessão são gravados num **lote atômico** (`WriteBatch`): tudo ou nada.
- A apuração usa **snapshot listeners**: o Firestore avisa o programa a cada mudança, sem consultas repetidas (economiza a cota gratuita).
- O voto **não guarda nenhum dado do eleitor** (voto secreto).
- As coleções são compatíveis com a versão anterior: nada é migrado nem apagado automaticamente.

## 8. Programação Orientada a Objetos

| Conceito | Onde está |
|---|---|
| **Abstração** | `Candidato` (classe abstrata) e `RepositorioUrna` (fonte de dados abstrata) |
| **Herança** | `DeputadoFederal` e `Presidente` estendem `Candidato`; `FirestoreRepositorio` e `MemoriaRepositorio` estendem `RepositorioUrna` |
| **Polimorfismo** | `getCargo()`, `getDetalhe()` e `preencherDocumento()` mudam por subclasse; a interface usa `RepositorioUrna` sem saber se os dados vêm do Firestore ou da memória |
| **Encapsulamento** | Atributos `private`; validação no construtor de `Candidato` (dígitos do número, campos obrigatórios); regras da sessão dentro de `Votacao` (ordem dos cargos, finalização) |
| **Enum** | `Cargo` (nome, dígitos, sistema, ordem), `TipoVoto`, `StatusVotacao` |
| **Padrões de projeto** | Fábrica (`Candidato.criar`), Observer (`adicionarOuvinte`), Repository (`RepositorioUrna`) |

```java
public class DeputadoFederal extends Candidato {           // herança
    private final String estado;                         // encapsulamento

    @Override
    public Cargo getCargo() { return Cargo.DEPUTADO_FEDERAL; }   // polimorfismo

    @Override
    public String getDetalhe() { return "Estado: " + estado; }
}
```

Diagrama de classes e diagrama de estados da urna: [`docs/ARQUITETURA.md`](docs/ARQUITETURA.md).

## 9. Estrutura do projeto

```
urna-cidada-av3/
├── src/main/java/br/com/urnacidade/
│   ├── Main.java                  conexão com o Firebase e escolha de modo
│   ├── Pastas.java                localiza as pastas fotos, sons e credenciais
│   ├── modelo/                    regras de negócio (sem Swing e sem Firebase)
│   │   Cargo, Candidato, DeputadoFederal, Presidente, Voto, TipoVoto,
│   │   Votacao, StatusVotacao, Apuracao
│   ├── dados/                     persistência
│   │   RepositorioUrna, FirestoreRepositorio, MemoriaRepositorio, FirebaseService
│   ├── ui/                        telas
│   │   JanelaPrincipal, PainelUrna, PainelApuracao, PainelEducacao,
│   │   PainelAdministracao, DialogoCandidato, FotoUtil, Sons
│   │   ├── urna/                  UrnaEletronica, TelaVoto, TeclaUrna, DigitosVisor
│   │   └── componentes/           Tema, Cartao, Botao, Etiqueta, Icone, Avatar, layouts
│   └── testes/                    TesteRegras, TesteConexaoFirebase
├── docs/                          documentação técnica, diagramas, evidências e telas
├── fotos/                         retratos ilustrados dos candidatos fictícios
├── sons/                          sons personalizados (opcional)
├── credenciais/                   chave do Firebase (não versionada)
├── historico/versao-anterior/     código e README da versão anterior
├── executar.bat · executar-demo.bat · compilar.bat
└── pom.xml
```

## 10. Testes

- **`testes/TesteRegras`:** 25 verificações automáticas das regras de negócio, sem internet: fábrica de candidatos, polimorfismo, validação do número, ordem dos cargos, voto fora de ordem, finalização incompleta, voto secreto, busca de candidato, percentuais sobre válidos, número repetido no cadastro e zerar apuração.
- **`testes/TesteConexaoFirebase`:** confere a credencial e lista os candidatos do Firestore (somente leitura).
- **Testes manuais:** votos válidos, brancos e nulos; correção; confirmação; gravação e conferência dos documentos no console do Firebase; apuração em tempo real; cadastro de candidatos e fotos.

## 11. Objetivos de Desenvolvimento Sustentável (ODS)

**ODS 16 – Paz, Justiça e Instituições Eficazes** (correlação primária)

- **Meta 16.6** – instituições eficazes, responsáveis e transparentes: ao simular a urna, jovens entendem na prática como funciona uma das principais instituições da democracia brasileira, fortalecendo a confiança no processo.
- **Meta 16.7** – tomada de decisão responsiva, inclusiva, participativa e representativa: prepara quem vai votar pela primeira vez para participar de forma consciente.
- **Meta 16.10** – acesso público à informação e proteção das liberdades fundamentais: o módulo sobre fake news e deepfakes fortalece a capacidade crítica diante de informações manipuladas.

**ODS 4 – Educação de Qualidade** (correlação secundária)

- **Meta 4.7** – conhecimentos para a cidadania: a oficina leva à escola conteúdo prático sobre processo eleitoral e alfabetização midiática, aproximando a universidade da educação básica.

## 12. Evolução em relação à versão anterior

| Aspecto | Versão anterior | Versão atual |
|---|---|---|
| Interface | Janela Swing simples | Interface moderna em Swing: urna com teclas físicas, visor fiel à urna real, abas e apuração ao vivo |
| Organização | Um pacote único | Pacotes `modelo`, `dados`, `ui`, `testes` |
| Banco | Leitura a cada consulta | Tempo real com *snapshot listeners* e gravação em lote atômico |
| Fotos | Apenas por link (campo vazio no banco) | Exibidas na urna, na apuração e na administração, salvas no Firestore |
| Educação | Não havia | Aba Educação e Cidadania com quiz e ODS |
| Administração | Não havia | Cadastro de candidatos, fotos e zerar apuração |
| Sem internet | Não abria | Modo demonstração |
| Testes | Classes de teste manuais | `TesteRegras` com 25 verificações automáticas |

O código e o README da versão anterior estão preservados em [`historico/versao-anterior/`](historico/versao-anterior/).

## 13. Documentação

- [`docs/ARQUITETURA.md`](docs/ARQUITETURA.md) – diagrama de classes e de estados da versão atual
- [`docs/Urna Cidada Documentacao Tecnica.docx`](docs/Urna%20Cidada%20Documentacao%20Tecnica.docx) – documentação técnica
- [`docs/diagrama_casos_de_uso_urna_cidada.svg`](docs/diagrama_casos_de_uso_urna_cidada.svg) – casos de uso
- [`docs/diagrama_classes_urna_cidada.svg`](docs/diagrama_classes_urna_cidada.svg) – diagrama de classes (versão anterior)
- [`docs/modelagem_nosql_urna_cidada.svg`](docs/modelagem_nosql_urna_cidada.svg) – modelagem NoSQL
- [`docs/evidencias/`](docs/evidencias/) – evidências do banco de dados Firebase

## 14. Limitações

O Urna Cidadã é um protótipo acadêmico destinado exclusivamente à simulação educativa. Não possui os mecanismos de segurança, identificação do eleitor, autenticação e auditoria necessários para eleições oficiais. Diferente da urna oficial, que não é conectada à internet, este simulador usa a nuvem de propósito, para exibir a apuração ao vivo durante a oficina.

## Referências

- BRASIL. Tribunal Superior Eleitoral. *Simulador de votação*. https://www.tse.jus.br/hotsites/simulador-de-votacao/
- BRASIL. Ministério da Educação. *Base Nacional Comum Curricular (BNCC)*. Brasília: MEC, 2018.
- NAÇÕES UNIDAS NO BRASIL. *ODS 16 – Paz, Justiça e Instituições Eficazes*. https://brasil.un.org/pt-br/sdgs/16
- NAÇÕES UNIDAS NO BRASIL. *ODS 4 – Educação de Qualidade*. https://brasil.un.org/pt-br/sdgs/4
- NAÇÕES UNIDAS NO BRASIL. *Campanha #InformaçãoDeVerdade*. https://brasil.un.org/pt-br
- GOOGLE. *Documentação oficial do Firebase*. https://firebase.google.com/docs
- ORACLE. *Java Platform, Standard Edition – Documentação da API Swing*. https://docs.oracle.com/javase/

---

Projeto de Extensão | Programação Orientada a Objetos (AV3) | Ciência da Computação | UNIJORGE | 2026
