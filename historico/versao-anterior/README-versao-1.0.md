# Urna Cidadã

## Simulação Educativa do Voto Eletrônico e Combate à Desinformação em Ano Eleitoral

Projeto de Extensão III desenvolvido pelos estudantes do 3º semestre do curso de Ciência da Computação do Centro Universitário Jorge Amado (UNIJORGE).

## 1. Sobre o projeto

O Urna Cidadã é um sistema de simulação educativa do voto eletrônico, desenvolvido com o objetivo de aproximar os estudantes do processo eleitoral brasileiro, incentivar a participação cidadã e contribuir para o combate à desinformação.

O sistema foi desenvolvido utilizando os conceitos de Programação Orientada a Objetos, com interface gráfica em Java Swing e integração com o banco de dados Firebase Cloud Firestore.

O projeto possui finalidade exclusivamente acadêmica e educativa, sem vínculo com o sistema oficial de votação do Tribunal Superior Eleitoral (TSE).

## 2. Integrantes da equipe

- Luiz Gustavo Alcântara Couto
- Matheus Xavier Dantas
- Ryan Torres
- Carlos Henrique Conceição Santos da Cruz
- Tiago Guimarães Ferreira
- Stephanie Frias França

**Instituição:** Centro Universitário Jorge Amado (UNIJORGE)

**Curso:** Ciência da Computação

**Semestre:** 3º semestre

**Professor orientador:** Nirton Afonso de Oliveira Filho

**Local:** Salvador - BA

**Ano:** 2026

## 3. Objetivos do projeto

- Simular o funcionamento de uma urna eletrônica.
- Incentivar a participação cidadã.
- Promover a conscientização sobre a desinformação eleitoral.
- Aplicar os conceitos de Programação Orientada a Objetos.
- Integrar uma aplicação Java com um banco de dados em nuvem.
- Proporcionar uma experiência educativa e interativa.

## 4. Tecnologias utilizadas

- Java 21
- Java Swing
- Apache Maven
- Firebase Cloud Firestore
- Firebase Admin SDK
- Visual Studio Code
- Git
- GitHub
- UML

## 5. Funcionalidades do sistema

- Menu principal.
- Votação para deputado federal com quatro dígitos.
- Votação para presidente com dois dígitos.
- Consulta dos candidatos no Firebase.
- Exibição do nome e partido do candidato.
- Registro de votos válidos, brancos e nulos.
- Correção do número digitado.
- Confirmação do voto.
- Transição automática entre os cargos.
- Finalização da sessão de votação.
- Armazenamento dos votos no Firebase.
- Consulta dos resultados por cargo.
- Contagem dos votos válidos, brancos e nulos.

## 6. Programação Orientada a Objetos

### Encapsulamento

Os atributos das classes são protegidos por modificadores de acesso, permitindo o controle dos dados por meio de métodos.

### Herança

As classes DeputadoFederal e Presidente herdam atributos e comportamentos da classe abstrata Candidato.

### Polimorfismo

As subclasses implementam comportamentos específicos por meio da sobrescrita dos métodos definidos na classe Candidato.

### Abstração

A classe abstrata Candidato representa as características comuns dos candidatos, permitindo a especialização de cada cargo eleitoral.

## 7. Estrutura do projeto

    urna-cidade/
    ├── src/
    │   └── main/
    │       └── java/
    │           └── br/com/urnacidade/
    │               ├── Main.java
    │               ├── Candidato.java
    │               ├── DeputadoFederal.java
    │               ├── Presidente.java
    │               ├── Voto.java
    │               ├── Votacao.java
    │               ├── TipoVoto.java
    │               ├── FirebaseService.java
    │               ├── TelaUrna.java
    │               ├── TelaResultado.java
    │               ├── TesteUrna.java
    │               ├── TesteResultado.java
    │               └── TesteSalvarVoto.java
    ├── pom.xml
    ├── .gitignore
    └── README.md

## 8. Banco de dados

O sistema utiliza o Firebase Cloud Firestore para armazenar e consultar informações.

O banco de dados possui três coleções principais:

| Coleção | Finalidade |
|---|---|
| candidatos | Armazenamento dos dados dos candidatos |
| votos | Registro dos votos realizados |
| votacoes | Registro das sessões de votação |

Os votos são classificados em três tipos:

- VALIDO
- BRANCO
- NULO

## 9. Modelagem do sistema

A modelagem do projeto foi desenvolvida utilizando:

- Diagrama de classes UML.
- Diagrama de casos de uso UML.
- Diagrama de modelagem do banco de dados Firebase.

Os diagramas e a documentação técnica serão disponibilizados na pasta docs do repositório.

## 10. Instalação e execução

### Pré-requisitos

- Java JDK 21.
- Apache Maven.
- Visual Studio Code ou outra IDE compatível com Java.
- Projeto configurado no Firebase Cloud Firestore.
- Credenciais autorizadas para acesso ao Firebase.
- Conexão com a internet.

### Configuração

1. Clone o repositório:

       git clone https://github.com/luizgustavo-git/urna-cidada.git

2. Abra a pasta do projeto no Visual Studio Code.

3. Configure um projeto próprio no Firebase Cloud Firestore.

4. Cadastre os candidatos fictícios conforme a modelagem do banco de dados.

5. Configure a variável de ambiente GOOGLE_APPLICATION_CREDENTIALS com o caminho da sua credencial privada do Firebase.

6. Compile o projeto:

       mvn clean compile

7. Execute a classe Main.java utilizando a IDE.

### Segurança

As credenciais privadas do Firebase não são disponibilizadas neste repositório.

O arquivo .gitignore foi configurado para impedir o versionamento dos arquivos de credenciais e de arquivos desnecessários.

Cada ambiente de execução deve utilizar credenciais próprias e autorizadas.

## 11. Testes do sistema

Foram realizados testes manuais durante o desenvolvimento do protótipo, incluindo:

- Consulta dos candidatos.
- Votação para deputado federal.
- Votação para presidente.
- Registro de votos válidos.
- Registro de votos brancos e nulos.
- Correção e confirmação do voto.
- Finalização da votação.
- Integração com o Firebase.
- Consulta dos resultados.

Os testes manuais realizados pela equipe indicaram o funcionamento das principais funcionalidades do sistema.

## 12. Objetivos de Desenvolvimento Sustentável (ODS)

### ODS 16 — Paz, Justiça e Instituições Eficazes

O projeto busca incentivar a participação cidadã, o acesso à informação e a conscientização sobre a importância das instituições democráticas.

### ODS 4 — Educação de Qualidade

O projeto contribui para a aprendizagem por meio de uma atividade educativa que utiliza a tecnologia como ferramenta de conscientização e desenvolvimento do conhecimento.

## 13. Limitações do sistema

O Urna Cidadã é um protótipo acadêmico destinado exclusivamente à simulação educativa.

O sistema não possui os mecanismos de segurança, autenticação e auditoria necessários para a realização de eleições oficiais.

## 14. Considerações finais

O desenvolvimento do Urna Cidadã possibilitou a aplicação prática dos conhecimentos adquiridos durante o curso de Ciência da Computação, especialmente os conceitos de Programação Orientada a Objetos, desenvolvimento de interfaces gráficas e integração com bancos de dados em nuvem.

Além dos conhecimentos técnicos, o projeto busca contribuir para a formação cidadã e para a conscientização sobre a importância do voto e do combate à desinformação.

---

Projeto de Extensão III | Ciência da Computação | UNIJORGE | 2026
