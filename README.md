# event-service

Serviço de eventos do PulsePass: mantém os eventos, os setores e os lotes cadastrados pelos organizadores, publica a vitrine e controla o estoque de ingressos. Nesta versão o serviço oferece a localidade (estados e municípios do IBGE) e o cadastro do evento (criação, alteração, listagem e detalhe).

## Subir localmente

Para subir o serviço só é necessário o Docker: a imagem compila a aplicação com o JDK que ela mesma traz. O Java 21 só é necessário para rodar o `./mvnw` (lint e testes) fora do container.

```bash
./infrastructure/service-start.sh [test|development]
./infrastructure/service-stop.sh [test|development]
```

O script cria a rede `pulse-pass` e o `infrastructure/.env` (a partir do `.env.example`) quando não existem, derruba o ambiente do mesmo modo e sobe o serviço. O modo padrão é `test`, também no `service-stop.sh`. Para cada par `<NAME>_TEST_URL` / `<NAME>_DEVELOPMENT_URL` do `.env`, o script exporta `<NAME>_URL` conforme o modo, então novas dependências externas não exigem mudar o script.

Modo `test`: o serviço é autossuficiente e sobe a API, um MySQL próprio e um MockServer no lugar do organization-service, no projeto `event-service-test`. A API fica em `http://localhost:8083` (`API_PORT`), o MySQL em `localhost:3310` e o MockServer em `localhost:1084`. É o modo usado pela CI e pelos testes de integração. O `service-stop.sh test` remove containers, volumes e imagens locais desse modo.

Modo `development`: sobe só a API (container `event-service-api`, projeto `event-service`), em `http://localhost:8093` (`DEVELOPMENT_API_PORT`), apontando para o `organization-service-api` e usando o MySQL compartilhado `pulse-pass-mysql`. Por isso o `pulse-pass-infrastructure` precisa estar de pé e saudável; se não estiver, o script termina com erro pedindo para subi-lo. No MySQL compartilhado o script cria, como root, o usuário do `.env` com permissão apenas no schema `event` e aplica o `database.sql`. O `database.sql` é idempotente, então rodar o script de novo não duplica nada, mas também não recria o que já existe: mudanças em tabelas só aparecem no development depois de reiniciar a infraestrutura compartilhada (que apaga o MySQL) e subir o serviço de novo. O `service-stop.sh development` derruba só a API e não mexe no MySQL compartilhado.

Usuário, senha e schema do `.env` não podem conter aspas nem barra invertida, pois são interpolados no SQL do modo `development`.

Os dois modos podem rodar ao mesmo tempo.

## Banco e carga do IBGE

O `infrastructure/database.sql` cria o schema `event` (estados, municípios, situações do evento, eventos e histórico) e carrega os 27 estados e os 5.571 municípios do IBGE com `INSERT IGNORE`, de modo que a carga também é idempotente.

## Rotas

As rotas de localidade são públicas e não exigem nenhum header de autenticação.

| Rota | Descrição |
| --- | --- |
| `GET /event/states?page=&page_size=` | Lista os estados (`state_key`, `acronym`, `name`) ordenados por nome. |
| `GET /event/states/{state_key}/cities?name=&page=&page_size=` | Lista os municípios do estado (`city_key`, `name`) ordenados por nome; `name` filtra pelo início do nome. Estado inexistente responde 404 (`EVT00001`). |

As rotas do evento exigem o header `selected-agent-key` (a pessoa jurídica da sessão, 401 `GEN00401` quando ausente). Antes de qualquer operação, o serviço consulta o organization-service (`GET /organization/internal/organizations/{organization_key}`, com o header `internal-token`) e só prossegue se a organização existir, pertencer à pessoa jurídica do `selected-agent-key` e estiver `APPROVED`. Organização inexistente responde 404 (`EVT00009`); organização de outra pessoa jurídica ou não aprovada responde 403 (`GEN00403`). Se o organization-service falhar, a resposta é 422 (`EVT00008`).

| Rota | Descrição |
| --- | --- |
| `POST /event/organizations/{organization_key}/events` | Cria o evento com situação `DRAFT` e grava a primeira linha do histórico. Responde 201. |
| `PUT /event/organizations/{organization_key}/events/{event_key}` | Substitui os campos editáveis do evento. Só é permitido antes da abertura das vendas (`EVT00007`); evento inexistente ou de outra organização responde 404 (`EVT00003`). |
| `GET /event/organizations/{organization_key}/events?event_status=&name=&page=&page_size=` | Lista os eventos da organização, do mais recente para o mais antigo; `event_status` filtra pela situação (`DRAFT` ou `PUBLISHED`) e `name` pelo início do nome. |
| `GET /event/organizations/{organization_key}/events/{event_key}` | Detalha o evento; inexistente ou de outra organização responde 404 (`EVT00003`). |

O corpo do `POST` e do `PUT` tem `name` (até 120), `description` (até 600), `venue_name` (até 255), `address` (até 255), `city_key`, `cover_image_url` (até 2048, começando com `http://` ou `https://`), `starts_at`, `gates_open_at` (opcional) e `sales_open_at`. As datas são ISO 8601 com fuso, gravadas em UTC e devolvidas com `Z`. As regras de negócio respondem 422: município inexistente (`EVT00002`), abertura das vendas fora do futuro (`EVT00004`), abertura das vendas depois do início (`EVT00005`) e abertura dos portões depois do início (`EVT00006`).

A paginação padrão é `page=1` e `page_size=30` (máximo 100), e a resposta tem o formato `{ "data": [...], "pagination": { "page", "page_size" } }`.

## Lint e testes

```bash
./mvnw checkstyle:check        # Checkstyle
./mvnw test                    # testes unitários (relatório JaCoCo em target/site/jacoco)
./mvnw test -Pintegration      # testes de integração (exigem o compose no ar)
```
