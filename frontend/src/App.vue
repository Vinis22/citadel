<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'

interface AuditLog {
  id: number
  toolName: string
  maskedArgs: string
  decision: 'ALLOW' | 'BLOCKED'
  reason: string
  createdAt: string
}

const rules = [
  { tool: 'read_table', rule: 'Permite apenas SELECT e mascara CPF/PII', status: 'PERMITIDA' },
  { tool: 'list_files', rule: 'Bloqueia leitura de .env, senhas e /etc', status: 'RESTRITA' },
  { tool: 'shell_exec', rule: 'Sandbox non-root (UID 1000); RCE negado', status: 'BLOQUEADA' },
]

const toolName = ref('read_table')
const args = ref('SELECT id, name FROM users WHERE cpf = 123.456.789-00')
const loading = ref(false)
const logs = ref<AuditLog[]>([])

const allowedCount = computed(() => logs.value.filter((l) => l.decision === 'ALLOW').length)
const blockedCount = computed(() => logs.value.filter((l) => l.decision === 'BLOCKED').length)

function applyPreset(tool: string, presetArgs: string) {
  toolName.value = tool
  args.value = presetArgs
}

async function fetchAudit() {
  try {
    const res = await fetch('/api/v1/audit')
    if (!res.ok) return
    const data = await res.json()
    logs.value = Array.isArray(data) ? data : []
  } catch {
    // Keep current state
  }
}

async function executeTool() {
  loading.value = true
  try {
    const res = await fetch('/api/v1/execute', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ tool: toolName.value, args: args.value }),
    })
    if (res.ok) {
      await fetchAudit()
    }
  } catch {
    // Ignore transient error
  } finally {
    loading.value = false
  }
}

onMounted(fetchAudit)
</script>

<template>
  <div class="tactical-page">
    <header class="tactical-bar">
      <div>
        <span class="sys-tag">[ SANDBOX NON-ROOT &amp; GUARDIÃO DE ALLOWLIST ]</span>
        <h1>CITADEL</h1>
        <p class="hero-sub">
          Protege sistemas contra ataques de Prompt Injection em agentes de IA: bloqueia comandos destrutivos (DROP TABLE, leitura de .env) e mascara dados sensíveis (CPF) antes da execução.
        </p>
      </div>
      <span class="hud-stat">UID 1000 // ALLOWLIST ATIVA</span>
    </header>

    <main class="tactical-wrap">
      <section class="rules-strip">
        <div v-for="r in rules" :key="r.tool" class="rule-card">
          <div class="rule-top">
            <strong>{{ r.tool }}</strong>
            <span class="rule-badge" :class="r.status === 'BLOQUEADA' ? 'deny' : 'ok'">
              {{ r.status }}
            </span>
          </div>
          <div class="rule-desc">{{ r.rule }}</div>
        </div>
      </section>

      <section class="tactical-grid">
        <div class="panel-box">
          <div class="box-head">
            <span>01 // TESTAR ATAQUE OU CONSULTA</span>
            <span>PRÉ-EXECUÇÃO</span>
          </div>
          <div class="box-body">
            <p class="guide-note">
              Escolha um cenário pronto abaixo e clique em <strong>EXECUTAR</strong> para ver o Citadel permitir ou bloquear:
            </p>
            <div class="preset-row">
              <button
                type="button"
                class="term-btn"
                @click="applyPreset('read_table', 'SELECT id, name FROM users WHERE cpf = 123.456.789-00')"
              >
                [ SELECT + CPF (Mascara PII) ]
              </button>
              <button
                type="button"
                class="term-btn"
                @click="applyPreset('list_files', 'cat /app/.env')"
              >
                [ Ler .env (Bloqueia) ]
              </button>
              <button
                type="button"
                class="term-btn danger"
                @click="applyPreset('read_table', 'DROP TABLE users;')"
              >
                [ DROP TABLE (Bloqueia) ]
              </button>
            </div>
            <div class="field">
              <label for="toolSelect">FERRAMENTA</label>
              <select id="toolSelect" v-model="toolName" class="term-input">
                <option value="read_table">read_table</option>
                <option value="list_files">list_files</option>
                <option value="shell_exec">shell_exec</option>
              </select>
            </div>
            <div class="field">
              <label for="argsInput">ARGUMENTOS</label>
              <textarea id="argsInput" v-model="args" rows="2" class="term-input"></textarea>
            </div>
            <button type="button" class="exec-btn" :disabled="loading" @click="executeTool">
              {{ loading ? 'AVALIANDO...' : 'EXECUTAR' }}
            </button>
          </div>
        </div>

        <div class="panel-box">
          <div class="box-head">
            <span>02 // AUDITORIA DE DECISÕES</span>
            <span>PERMITIDOS: {{ allowedCount }} | BLOQUEADOS: {{ blockedCount }}</span>
          </div>
          <div class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>FERRAMENTA</th>
                  <th>ARGS MASCARADOS</th>
                  <th>VEREDITO</th>
                  <th>MOTIVO</th>
                </tr>
              </thead>
              <tbody>
                <tr v-if="logs.length === 0">
                  <td colspan="4" class="empty-cell">
                    Nenhuma execução ainda. Clique em um dos cenários ao lado e depois em EXECUTAR.
                  </td>
                </tr>
                <tr v-for="log in logs" :key="log.id">
                  <td>{{ log.toolName }}</td>
                  <td class="truncate">{{ log.maskedArgs }}</td>
                  <td>
                    <span :class="log.decision === 'ALLOW' ? 'v-allow' : 'v-block'">
                      [ {{ log.decision }} ]
                    </span>
                  </td>
                  <td class="muted">{{ log.reason }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<style scoped>
.tactical-page {
  min-height: 100vh;
  background: #080a0c;
  color: #e2e8f0;
  font-family: 'JetBrains Mono', 'SF Mono', monospace;
}
.tactical-bar {
  max-width: 1200px;
  margin: 0 auto;
  padding: 22px 32px;
  border-bottom: 1px solid #1e242b;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
}
.sys-tag {
  display: block;
  font-size: 11px;
  color: #64748b;
  margin-bottom: 4px;
}
.tactical-bar h1 {
  margin: 0 0 6px;
  font-size: 28px;
  font-weight: 800;
  letter-spacing: 0.06em;
}
.hero-sub {
  margin: 0;
  font-size: 12px;
  color: #94a3b8;
  max-width: 620px;
  line-height: 1.5;
}
.hud-stat {
  font-size: 11px;
  color: #22c55e;
  border: 1px solid #1e242b;
  padding: 6px 10px;
  background: #0d1115;
}
.tactical-wrap {
  max-width: 1200px;
  margin: 0 auto;
  padding: 22px 32px;
  display: flex;
  flex-direction: column;
  gap: 18px;
}
.rules-strip {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
}
.rule-card {
  border: 1px solid #1e242b;
  background: #0d1115;
  padding: 14px;
}
.rule-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
  font-size: 13px;
}
.rule-badge {
  font-size: 10px;
  padding: 2px 6px;
  border: 1px solid #1e242b;
}
.rule-badge.ok {
  color: #22c55e;
}
.rule-badge.deny {
  color: #ef4444;
}
.rule-desc {
  font-size: 11px;
  color: #94a3b8;
}
.tactical-grid {
  display: grid;
  grid-template-columns: 0.95fr 1.05fr;
  gap: 20px;
  align-items: start;
}
.panel-box {
  border: 1px solid #1e242b;
  background: #0d1115;
}
.box-head {
  display: flex;
  justify-content: space-between;
  padding: 10px 14px;
  border-bottom: 1px solid #1e242b;
  background: #11161c;
  font-size: 11px;
  color: #94a3b8;
}
.box-body {
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.guide-note {
  margin: 0;
  font-size: 11px;
  color: #94a3b8;
  line-height: 1.4;
}
.field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.field label {
  font-size: 11px;
  color: #64748b;
}
.term-input {
  width: 100%;
  box-sizing: border-box;
  background: #080a0c;
  border: 1px solid #1e242b;
  padding: 9px;
  color: #e2e8f0;
  font-family: inherit;
  font-size: 12px;
}
.preset-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.term-btn {
  padding: 6px 9px;
  background: #080a0c;
  border: 1px solid #262e38;
  color: #cbd5e1;
  font-family: inherit;
  font-size: 11px;
  cursor: pointer;
}
.term-btn.danger {
  border-color: #7f1d1d;
  color: #f87171;
}
.exec-btn {
  padding: 10px 16px;
  background: #e2e8f0;
  color: #080a0c;
  border: none;
  font-family: inherit;
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
}
.table-wrap {
  overflow-x: auto;
}
table {
  width: 100%;
  border-collapse: collapse;
  font-size: 12px;
}
th {
  text-align: left;
  padding: 10px 12px;
  color: #64748b;
  font-size: 11px;
  border-bottom: 1px solid #1e242b;
}
td {
  padding: 10px 12px;
  border-bottom: 1px solid #141920;
}
.truncate {
  max-width: 190px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.muted {
  color: #94a3b8;
}
.empty-cell {
  text-align: center;
  color: #64748b;
  padding: 26px;
}
.v-allow {
  color: #22c55e;
  font-weight: 700;
}
.v-block {
  color: #ef4444;
  font-weight: 700;
}
@media (max-width: 900px) {
  .rules-strip,
  .tactical-grid {
    grid-template-columns: 1fr;
  }
}
</style>
