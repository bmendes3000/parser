# parser

Job Spring Batch para processar um arquivo de access log e bloquear os
endereços IP que ultrapassarem um limite de acessos em uma janela de tempo.

## O que faz

O job `loadParseJob` tem dois passos:

1. **`stepParserFileLog`** (chunk de 5000): lê o arquivo de log linha a
   linha, converte cada linha
   (`2017-01-01 13:00:00.000|192.168.1.10|GET|200|/home`) em um registro e
   salva em `TbAccessAddress`.
2. **`stepBlockAccessThreft`** (chunk de 3): busca os IPs cuja quantidade
   de acessos na janela (`startDate` + `duration`) ultrapassa o
   `threshold`, carimba a data do bloqueio e a descrição, e salva em
   `TbBlockedAddress` — imprimindo cada IP bloqueado no console.

## Stack

- Java 25
- Spring Boot 4.2.0 (Spring Batch 6.1)
- MySQL 8 (via Docker) em execução; H2 em memória nos testes
- JUnit 5 + Mockito + spring-batch-test
- Maven Wrapper

## Como rodar

Suba o MySQL (defina as senhas no ambiente — nenhum valor vem embutido
nos arquivos do projeto):

```bash
export MYSQL_PASSWORD='<senha-do-usuario-do-banco>'
export MYSQL_ROOT_PASSWORD='<senha-do-root>'
docker compose up -d
```

Rode a aplicação:

```bash
export DATABASE_PASSWORD='<senha-do-usuario-do-banco>'
./mvnw spring-boot:run
# ou, depois do build:
java -jar target/parser-0.0.1-SNAPSHOT.jar \
  --accesslog=/path/to/file \
  --startDate=2017-01-01.13:00:00 \
  --duration=hourly \
  --threshold=100
```

Argumentos (os mesmos do projeto original):

| Argumento | Exemplo | Descrição |
| --- | --- | --- |
| `--accesslog` | `/path/to/access.log` | Caminho do arquivo de log |
| `--startDate` | `2017-01-01.13:00:00` | Início da janela, formato `yyyy-MM-dd.HH:mm:ss` |
| `--duration` | `hourly` ou `daily` | Duração da janela (1 hora ou 1 dia) |
| `--threshold` | `100` | Bloqueia IPs com mais acessos que esse valor na janela |

O job termina com código de saída `0` quando completa e `1` em caso de
argumentos inválidos, erro de lançamento ou job não completado. Rodar
duas vezes com os mesmos argumentos falha com
`JobInstanceAlreadyCompleteException` — comportamento original preservado;
mude algum parâmetro para uma nova execução.

## Configuração

A conexão com o MySQL vem de variáveis de ambiente:

| Variável | Padrão | Descrição |
| --- | --- | --- |
| `DATABASE_URL` | `jdbc:mysql://localhost:3306/DbParser?...` | URL JDBC (o banco é criado se não existir) |
| `DATABASE_USERNAME` | `parser-app` | Usuário do banco |
| `DATABASE_PASSWORD` | — (sem padrão) | Senha do banco |
| `SPRING_PROFILES_ACTIVE` | — | `test` nos testes (H2 em memória) |

Nunca coloque credenciais reais em arquivos commitados; use variáveis de
ambiente. As tabelas da aplicação (`TbAccessAddress`, `TbBlockedAddress`)
e as tabelas de metadados do Batch (`BATCH_*`) são criadas
automaticamente na inicialização, a partir de scripts idempotentes
(`schema.sql` e `db/batch-schema-mysql.sql`).

## Testes

```bash
./mvnw -B verify
```

Os testes usam H2 em memória — nenhum serviço externo é necessário. São
9 classes de teste:

- `AccessDetailLogFormatTest` — parse de linha de log válida e inválida.
- `FilterParamsFormatTest` — janela horária/diária e a peculiaridade
  preservada de duração desconhecida.
- `CommandLineArgumentsTest` — validação de todos os argumentos.
- `AccessLogFileReaderTest` — leitura do arquivo, incluindo linha vazia.
- `BlockedAddressProcessorTest` — descrição do bloqueio e data única por
  passo.
- `AccessLogServiceTest`, `AccessFilterServiceTest` — serviços de domínio
  sem Spring.
- `ParserJobRunnerTest` — códigos de saída do runner sem lançar o job.
- `ParserJobIntegrationTest` — o job completo com um log de exemplo:
  6 linhas em `TbAccessAddress` e 1 IP bloqueado em
  `TbBlockedAddress`.

## Organização do código (arquitetura hexagonal)

```
src/main/java/com/ef/
├── ParserApplication.java
├── domain/
│   ├── model/          # AccessDetailLog, BlockedAddress, FilterParams,
│   │                   # TypeDuration, ParserArguments (puros)
│   ├── format/         # AccessDetailLogFormat, FilterParamsFormat
│   ├── ports/in/       # SaveAccessLogUseCase, AccessFilterUseCase
│   ├── ports/out/      # AccessLogRepositoryPort, BlockedAddressRepositoryPort
│   └── service/        # AccessLogService, AccessFilterService
├── adapters/
│   ├── in/batch/       # AccessLogFileReader, AccessLogLineProcessor,
│   │                   # AccessLogWriter, BlockedAddressProcessor,
│   │                   # BlockedAddressWriter
│   ├── in/cli/         # CommandLineArguments, ParserJobRunner
│   └── out/persistence/ # AccessLogJdbcAdapter, BlockedAddressJdbcAdapter
└── infrastructure/
    └── config/         # BatchJobConfig (job + steps), DomainConfig
```

Regras: o domínio não importa Spring, Batch ou JDBC; os adaptadores
dependem do domínio; a infraestrutura faz o wiring do Spring.

## CI

- `.github/workflows/ci.yml` — build e testes em todo push/PR para
  `master`, com JDK 25 (testes em H2, sem serviços externos).
- `.github/workflows/auto-pr.yml` — a cada push em `feature/*`, roda
  build e testes e, se passarem, cria automaticamente um PR para a
  `master`. O merge é sempre manual.

## Desvios do original (detalhes em `RETRY_NOTES.md`)

- **Log4j 1.2.14 removido**: logging agora é SLF4J + Logback (padrão do
  Boot); `log4j.xml` excluído.
- **Spring Batch 6**: XML (`parser-job.xml`, `context.xml`,
  `mysql-database.xml`) substituído por configuração Java; `ItemWriter`
  agora recebe `Chunk`; o repositório em memória (`MapJobRepository`)
  não existe mais — o `JobRepository` é JDBC (MySQL em execução, H2 nos
  testes).
- **Off-by-one corrigido**: o reader original descartava o último IP da
  lista de bloqueios (`control < size - 1`); o novo reader retorna todos.
- **Tabelas de metadados**: o original apagava e recriava as tabelas do
  Batch a cada execução; agora são criadas uma vez, por script
  idempotente.
- **Saída**: o original saía com código `0` até em erro de validação;
  agora é `1` em erro.
- **Datas**: `java.util.Date`/`SimpleDateFormat` substituídos por
  `LocalDateTime`/`DateTimeFormatter` (mesmos formatos de texto).
- **SQL**: o prefixo de schema `DbParser.` foi removido das queries; o
  banco vem da URL JDBC. A coluna `returnCode` continua `INT` no DDL; a
  conversão de `String` para `INT` acontece no adaptador JDBC.
- **Credenciais**: usuário/senha do banco saíram do XML e do README e
  passaram a vir de variáveis de ambiente.

## Licença

MIT — veja o arquivo `LICENSE`.
