# API de Orçamento com Inteligência Artificial

Este é o meu projeto final da trilha de Spring Boot. Eu comecei estudando desde os conceitos mais básicos e usei este desafio para entender como uma inteligência artificial pode conversar com uma aplicação Java de verdade, sem colocar toda a responsabilidade dentro da IA.

## O que o projeto faz

A aplicação registra e consulta despesas financeiras. É possível usar os endpoints REST normalmente ou enviar um comando de voz.

Quando envio um áudio, o projeto segue este fluxo:

1. recebe o arquivo de áudio;
2. transforma a fala em texto com a OpenAI;
3. usa o `ChatClient` para entender o pedido;
4. escolhe uma ferramenta da aplicação com Tool Calling;
5. registra ou consulta as transações no MySQL;
6. monta uma resposta clara;
7. transforma a resposta em um arquivo MP3.

Um exemplo de comando é: **“Gastei 80 reais no mercado hoje”**.

## Melhorias que implementei

Além de registrar e listar gastos por categoria, eu acrescentei:

- consulta de transações por período;
- resumo financeiro por período;
- total geral de gastos;
- agrupamento dos totais por categoria;
- quantidade de transações em cada resumo;
- uma opção de testar a IA por texto, sem precisar gravar um áudio;
- categorias em português;
- validação dos dados recebidos;
- tratamento padronizado de erros;
- data em cada transação;
- armazenamento do dinheiro em centavos para evitar erros com `double`.

Também melhorei o prompt da IA. Agora ela deve responder em português, informar valores em reais, não inventar dados, avisar quando uma consulta não encontrar resultados e pedir uma informação quando o comando estiver incompleto.

## Tecnologias utilizadas

- Java 25;
- Spring Boot 4;
- Spring AI;
- OpenAI Chat, Whisper e Text-to-Speech;
- Spring Web;
- Spring Data JPA;
- Bean Validation;
- MySQL;
- Docker Compose;
- Maven;
- JUnit 5 e AssertJ.

## Organização do projeto

Eu mantive a separação em três partes principais:

```text
domain          regras e modelos do negócio
application     casos de uso da aplicação
infrastructure  API REST, banco de dados e integrações
```

Com isso, a IA não grava dados diretamente no banco. Ela apenas escolhe uma ferramenta, e essa ferramenta chama um caso de uso normal da aplicação.

## Pré-requisitos

Para executar o projeto, é necessário ter instalado:

- Java 25;
- Maven 3.9 ou superior;
- Docker e Docker Compose;
- uma chave da API da OpenAI com saldo disponível.

## Como executar

Primeiro, clone o repositório e entre na pasta:

```bash
git clone URL_DO_MEU_REPOSITORIO
cd orcamento-ia
```

Inicie o MySQL:

```bash
docker compose up -d
```

Configure a chave da OpenAI.

No PowerShell:

```powershell
$env:OPENAI_API_KEY="minha-chave"
```

No Linux ou macOS:

```bash
export OPENAI_API_KEY="minha-chave"
```

Depois, execute a aplicação:

```bash
mvn spring-boot:run
```

A API ficará disponível em `http://localhost:8080`.

> A chave nunca deve ser escrita no `application.properties` ou enviada para o GitHub.

## Categorias disponíveis

```text
ALIMENTACAO
CASA
EDUCACAO
LAZER
SAUDE
TRANSPORTE
OUTROS
```

## Como testar o fluxo principal

### 1. Criar uma transação sem IA

```bash
curl -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Compras do mercado",
    "amount": 80.50,
    "category": "ALIMENTACAO",
    "occurredOn": "2026-08-10"
  }'
```

### 2. Listar por categoria

```bash
curl http://localhost:8080/transactions/category/ALIMENTACAO
```

### 3. Consultar por período

```bash
curl "http://localhost:8080/transactions?startDate=2026-08-01&endDate=2026-08-31"
```

### 4. Consultar o resumo financeiro

```bash
curl "http://localhost:8080/transactions/summary?startDate=2026-08-01&endDate=2026-08-31"
```

### 5. Testar o entendimento da IA usando texto

```bash
curl -X POST http://localhost:8080/transactions/ai/text \
  -H "Content-Type: text/plain; charset=UTF-8" \
  --data "Quanto eu gastei em agosto de 2026?"
```

### 6. Enviar um comando de voz

```bash
curl -X POST http://localhost:8080/transactions/ai/voice \
  -F "file=@meu-audio.m4a" \
  --output resposta.mp3
```

O arquivo `resposta.mp3` terá a resposta falada pela IA.

## Como executar os testes automatizados

Os testes unitários não chamam a OpenAI e não gastam créditos:

```bash
mvn test
```

Eles verificam a regra de valor positivo, a conversão de centavos para reais e o cálculo dos totais por categoria e período.

## O que aprendi

Antes deste desafio, eu pensava na IA apenas como uma ferramenta que recebia uma pergunta e devolvia um texto. Durante o projeto, aprendi que ela também pode identificar uma intenção e solicitar a execução de uma função real por meio do Tool Calling.

Também entendi melhor a importância de separar o código em camadas. O domínio cuida das regras, os casos de uso organizam as ações e a infraestrutura conecta o sistema com HTTP, banco de dados e OpenAI. Essa separação deixou o projeto mais fácil de entender e testar.

Outra aprendizagem importante foi sobre valores financeiros. Em vez de usar `double`, passei a guardar os valores em centavos usando `long` e só converter para reais na resposta. Assim evito vários problemas de arredondamento.

Ainda tenho muito para aprender, mas este projeto me ajudou a juntar vários assuntos que eu estudava separadamente: Java, API REST, banco de dados, testes, Docker e inteligência artificial.

## Próximos passos

Como melhorias futuras, eu gostaria de adicionar autenticação, orçamento máximo por categoria, alertas quando o limite for ultrapassado e testes de integração do fluxo completo de áudio.

