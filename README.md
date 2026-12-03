# EventIF — Sistema de Gestão de Eventos Acadêmicos

## Integrante
- Davi Feitosa Costa

## Vídeo
- [Link do vídeo](https://youtu.be/y-wXeebYZKY)

## Pré-requisitos
- Docker e Docker Compose.
- Java 21 (docker compose já resolve)
- PostgreSQL 16 (docker compose já resolve)

## Como executar

Na raiz do projeto, execute:

```bash
docker compose up -d --build
```

Acesse: http://localhost:8080

Para encerrar:

```bash
docker compose down
```

## Variáveis de ambiente

| Variável | Valor padrão |
|---|---|
| POSTGRES_DB | eventif |
| POSTGRES_USER | eventif |
| POSTGRES_PASSWORD | eventif |
| DB_URL | jdbc:postgresql://db:5432/eventif |
| DB_USER | eventif |
| DB_PASSWORD | eventif |
| ADMIN_PASSWORD | admin123 |
| TZ | America/Fortaleza |

## Usuários de teste

| Perfil | E-mail | Senha |
|---|---|---|
| Administrador | admin@eventif.com | admin123 |
| Organizador | organizador@eventif.com | organizador123 |
| Participante | participante@eventif.com | participante123 |

## Estrutura do projeto

Os principais pacotes estão em `src/main/java/com/ifce/eventif/`:

- `config`: configurações da aplicação e segurança.
- `controller`: controladores.
- `dto`: objetos de transferência de dados.
- `exception`: tratamento de exceções.
- `model`: entidades e enums.
- `repository`: acesso ao banco de dados.
- `service`: regras de negócio.
- `util`: utilitários.

Os templates Thymeleaf estão em `src/main/resources/templates/`, e as migrações do banco em `src/main/resources/db/migration/`.

## Extras implementados

- Lista de espera com promoção automática após cancelamento.
- Prevenção de inscrições em atividades com horários sobrepostos.
- Emissão de certificados em PDF.
- Testes automatizados com JUnit e Mockito.