# Citadel — Non-Root Agent Sandbox & PII Guard

![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)
![Stack](https://img.shields.io/badge/Stack-Java%20%7C%20Spring%20Boot%20%7C%20PostgreSQL%20%7C%20Vue%203-0f172a)

**Citadel** é um ambiente de **Sandbox Non-Root (`UID 1000`)** e camada de proteção contra **Prompt Injection** para agentes de IA corporativos. Ele aplica **allowlist estrita de ferramentas**, **mascaramento automático de PII** (como CPF e dados sensíveis) e trilha de auditoria completa antes que qualquer payload chegue ao modelo ou saia para o usuário.

---

## Principais Funcionalidades

- **Proteção contra Prompt Injection:** Interceptação e bloqueio de tentativas de sequestro de instruções e exfiltração de dados.
- **Mascaramento Automático de PII:** Redação em tempo real de dados pessoais (ex.: CPF) em conformidade com a LGPD.
- **Execução Non-Root (`UID 1000`) & Allowlist:** Princípio do menor privilégio para ferramentas executadas por agentes.
- **Console de Auditoria (Vue 3 + TypeScript):** Inspeção em tempo real de eventos bloqueados, dados mascarados e decisões do guard.

---

## Arquitetura

```text
User Prompt / Agent Tool Call
       │
       ▼
Citadel Guard (Spring Boot)
  ├── 1. Prompt Injection Classifier
  ├── 2. PII Redactor (LGPD / CPF Masking)
  └── 3. Non-Root Tool Allowlist (UID 1000)
       │
       ▼
PostgreSQL (Security Audit Log) ──► Security Console (Vue 3)
```

---

## Como Executar

```bash
git clone https://github.com/Vinis22/citadel.git
cd citadel
docker compose up --build
```

Após subir os containers, acesse o console web na porta configurada no `docker-compose.yml`.

---

## Licença

Distribuído sob a licença **MIT**. Veja [LICENSE](LICENSE) para mais informações.
