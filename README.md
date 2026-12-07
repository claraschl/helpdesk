# Helpdesk

Sistema de chamados de suporte com duas áreas separadas, feito em **Java + Spring Boot**:

- **Página do usuário** (`/`): qualquer pessoa abre um chamado sem criar conta, recebe um protocolo e um código de acesso, acompanha o andamento e conversa por chat com o suporte.
> <img width="1284" height="849" alt="image" src="https://github.com/user-attachments/assets/b7faad94-e575-4fdc-973c-20aacaa121ee" />

- **Área do suporte** (`/suporte`): atendentes entram com login e senha, veem a fila de chamados, assumem atendimentos, mudam o status e respondem no chat. O suporte não cria chamados.

> <img width="1362" height="939" alt="image" src="https://github.com/user-attachments/assets/506cb93f-5428-4da2-abaf-e0bfc63fa20f" />


As mensagens do chat ficam salvas no banco, dentro de cada chamado.

> <img width="690" height="424" alt="image" src="https://github.com/user-attachments/assets/fa01fbf8-5b39-4468-9275-d08040fa9e08" />


## Funcionalidades

**Usuário (sem login)**
- Abrir chamado informando nome, e-mail, assunto, urgência e descrição
- Receber um protocolo + código de acesso (formato `ABCD-1234`)
- Acompanhar status e atendente
- Chat com o suporte (atualiza sozinho a cada 5 s)
- "Meus chamados" salvos no navegador para voltar com um clique

**Suporte (com login)**
- Painel com contadores (abertos, em andamento, críticos pendentes, resolvidos)
- Fila com filtros por status, urgência e busca por texto
- Detalhes do chamado, assumir atendimento, alterar status
- Chat com o solicitante

## Decisões de projeto
- **Acesso do usuário sem login:** o chamado só é acessível com *protocolo + código de acesso*. O código é aleatório (8 caracteres, gerado com `SecureRandom`), vai no cabeçalho HTTP (não na URL) e é comparado em tempo constante. Quem erra o protocolo ou o código recebe a mesma resposta, então ninguém descobre quais protocolos existem.
- **Login do suporte com sessão:** senhas guardadas com hash **BCrypt**; cookie de sessão `HttpOnly` e `SameSite=Lax`; rotas `/api/suporte/**` bloqueadas sem login (HTTP 401).
- **DTOs** separam o que entra e sai da API do que está no banco (o código de acesso nunca aparece em listagens).
- **Tratamento de erros centralizado:** a API devolve mensagens claras em português.
- **Front-end sem dependências:** HTML, CSS e JavaScript puros. Todo texto digitado é inserido com `textContent`, o que impede injeção de HTML/JS (XSS).
- **Regras de negócio** no serviço: responder a um chamado resolvido o reabre; chamado fechado não aceita mensagens até ser reaberto pelo suporte.

## Tecnologias
Java 21 · Spring Boot 3 (Web, Data JPA, Validation, Security) · H2 (desenvolvimento) · Maven · HTML/CSS/JS

## Como rodar
Pré-requisitos: JDK 21 (e Maven, ou use o IntelliJ).

```bash
mvn spring-boot:run
```

| O quê | Endereço |
|---|---|
| Página do usuário | http://localhost:8080 |
| Área do suporte | http://localhost:8080/suporte |
| Console do banco (H2) | http://localhost:8080/h2-console (`jdbc:h2:mem:helpdesk`, usuário `sa`, sem senha) |

**Login do suporte (desenvolvimento):** usuário `suporte`, senha `suporte123`.
Ao iniciar, são criados 4 chamados de exemplo; os códigos de acesso aparecem no terminal (para testar a página do usuário).

> Em produção, defina a variável de ambiente `HELPDESK_SENHA` com uma senha forte e desative o console do H2.

## API

**Pública** (protegida pelo código de acesso, enviado no cabeçalho `X-Codigo-Acesso`)

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/chamados` | Abre um chamado; devolve `id` e `codigoAcesso` |
| GET | `/api/chamados/{id}` | Consulta o chamado e o chat |
| POST | `/api/chamados/{id}/mensagens` | Envia mensagem no chat |

**Suporte** (exige login)

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/auth/login` | Entra (cria a sessão) |
| POST | `/api/auth/logout` | Sai |
| GET | `/api/auth/me` | Quem está logado |
| GET | `/api/suporte/chamados` | Lista a fila (`?status=`, `?prioridade=`) |
| GET | `/api/suporte/chamados/{id}` | Detalhes + chat |
| PATCH | `/api/suporte/chamados/{id}/status` | Altera o status |
| POST | `/api/suporte/chamados/{id}/assumir` | Assume o atendimento |
| POST | `/api/suporte/chamados/{id}/mensagens` | Responde no chat |

## Limitações conhecidas (e próximos passos)
- Banco em memória: os dados somem ao reiniciar (migra para PostgreSQL na fase 3).
- Um único usuário de suporte e um único perfil (sem administrador).
- Sem limite de tentativas de login nem notificações por e-mail.
- Atualização do chat por consulta periódica (polling); WebSocket seria a evolução natural.

## Roadmap
- [x] Fase 1: CRUD de chamados
- [x] Fase 2: separação usuário / suporte, login com sessão e chat por chamado
- [ ] Fase 3: PostgreSQL, múltiplos atendentes e perfil administrador, consultas com JOIN e relatórios
- [ ] Fase 4: testes automatizados, Docker e GitHub Actions
- [ ] Fase 5: deploy online, prints e demonstração
