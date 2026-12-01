# Arquitetura — Urna Cidadã 3.0

Três camadas: **modelo** (regras), **dados** (Firestore ou memória) e **ui** (Swing).
A interface só conhece a classe abstrata `RepositorioUrna`; trocar o banco não muda nenhuma tela.

```mermaid
classDiagram
    direction LR

    class Cargo {
        <<enumeration>>
        DEPUTADO_FEDERAL
        PRESIDENTE
        -String nome
        -int digitos
        -String sistema
        +getOrdem() int
        +deId(String) Cargo$
    }
    class TipoVoto {
        <<enumeration>>
        VALIDO
        BRANCO
        NULO
    }
    class StatusVotacao {
        <<enumeration>>
        NAO_INICIADA
        EM_ANDAMENTO
        FINALIZADA
    }

    class Candidato {
        <<abstract>>
        -String nome
        -String numero
        -String partido
        -String foto
        -String descricao
        +getCargo()* Cargo
        +getDetalhe()* String
        #preencherDocumento(Map)*
        +paraDocumento() Map
        +criar(...)$ Candidato
    }
    class DeputadoFederal {
        -String estado
        +getCargo() Cargo
        +getDetalhe() String
    }
    class Presidente {
        -String planoGoverno
        +getCargo() Cargo
        +getDetalhe() String
    }
    Candidato <|-- DeputadoFederal
    Candidato <|-- Presidente
    Candidato --> Cargo

    class Voto {
        -String id
        -Cargo cargo
        -String numeroCandidato
        -TipoVoto tipo
        -LocalDateTime dataHora
        +valido()$ Voto
        +branco()$ Voto
        +nulo()$ Voto
        +paraDocumento() Map
    }
    class Votacao {
        -String id
        -StatusVotacao status
        -List~Voto~ votos
        +iniciarVotacao()
        +getCargoAtual() Cargo
        +registrarVoto(Voto)
        +finalizarVotacao()
    }
    Votacao "1" *-- "2" Voto
    Votacao --> StatusVotacao
    Voto --> TipoVoto

    class Apuracao {
        +getResultado(Cargo) Resultado
        +getTotalVotos() long
        +somar(TipoVoto) long
    }

    class RepositorioUrna {
        <<abstract>>
        +iniciar()*
        +salvarVotacao(Votacao)*
        +salvarCandidato(Candidato, Candidato)*
        +excluirCandidato(Candidato)*
        +zerarApuracao()*
        +buscarCandidato(String, Cargo) Candidato
        +getApuracao() Apuracao
        +adicionarOuvinte(Runnable)
    }
    class FirestoreRepositorio
    class MemoriaRepositorio
    RepositorioUrna <|-- FirestoreRepositorio
    RepositorioUrna <|-- MemoriaRepositorio
    FirestoreRepositorio ..> FirebaseService
    RepositorioUrna ..> Apuracao

    class UrnaEletronica {
        -Fase fase
        -Votacao sessao
        +digitar / votarBranco / corrigir / confirmar
    }
    UrnaEletronica --> RepositorioUrna
    UrnaEletronica --> Votacao
```

## Fluxo de um voto

```mermaid
stateDiagram-v2
    [*] --> Aguarde
    Aguarde --> Votando: mesário libera (LIBERAR URNA / Enter)
    Votando --> Votando: CONFIRMA cargo 1 → cargo 2
    Votando --> Gravando: CONFIRMA último cargo
    Gravando --> Fim: lote gravado no Firestore
    Gravando --> Erro: sem conexão
    Erro --> Gravando: TENTAR NOVAMENTE
    Fim --> Aguarde: próximo eleitor (8 s)
```
