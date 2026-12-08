<template>
  <main class="lab">
    <div class="shell">
      <header class="top">
        <div class="brand">
          <span class="brand-icon" aria-hidden="true"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"><path d="m12 3 9 5-9 5-9-5 9-5Z M3 8v9l9 5 9-5V8 M12 13v9" stroke-linejoin="round"/></svg></span>
          <div><span class="brand-name">SmartPackaging</span><span class="brand-caption"> / SensorLab</span></div>
        </div>
        <div class="actions header-actions">
          <button class="button secondary" :disabled="loading" @click="loadSensors">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" aria-hidden="true"><path d="M20 11a8 8 0 0 0-14-5L3 9m0-5v5h5m-4 4a8 8 0 0 0 14 5l3-3m0 5v-5h-5" stroke-linecap="round" stroke-linejoin="round"/></svg>
            {{ loading ? 'A atualizar…' : 'Atualizar sensores' }}
          </button>
          <button class="button danger" :disabled="activeCount === 0" @click="simulationM.stopAll()"><span class="stop-symbol" aria-hidden="true"></span> Parar todas</button>
        </div>
      </header>

      <section class="intro" aria-labelledby="page-title">
        <div class="eyebrow"><span class="signal-dot"></span> MONITORIZAÇÃO / LABORATÓRIO</div>
        <h1 id="page-title">Sensor<span>Lab</span></h1>
        <p>Configura e executa simulações dos sensores associados aos teus volumes.</p>
      </section>

      <div class="stats" aria-label="Resumo da sessão">
        <div class="stat"><span class="stat-label">Volumes disponíveis</span><strong>{{ packages.length.toString().padStart(2, '0') }}</strong><span class="stat-hint">Com sensores ativos</span></div>
        <div class="stat"><span class="stat-label">Sensores no volume</span><strong>{{ sensors.length.toString().padStart(2, '0') }}</strong><span class="stat-hint">{{ selectedPackage === null ? 'Nenhum volume selecionado' : `Volume #${selectedPackage}` }}</span></div>
        <div class="stat"><span class="stat-label">Simuladores ativos</span><strong class="accent">{{ activeCount.toString().padStart(2, '0') }}</strong><span class="stat-hint"><span class="signal-dot" :class="{ idle: !activeCount }"></span>{{ activeCount ? 'Sessão em execução' : 'Nenhuma simulação ativa' }}</span></div>
        <div class="stat"><span class="stat-label">Eventos recentes</span><strong>{{ events.length.toString().padStart(2, '0') }}</strong><span class="stat-hint">Registo local da sessão</span></div>
      </div>

      <p v-if="error" role="alert" class="notice error">{{ error }}</p>
      <p v-if="loading" role="status" class="notice">A carregar sensores…</p>
      <div v-else-if="!error && packages.length === 0" class="empty-state"><h2>Sem sensores disponíveis</h2><p>Os volumes com sensores ativos vão aparecer aqui.</p><button class="button secondary" @click="loadSensors">Atualizar sensores</button></div>

      <nav v-if="packages.length" class="tabs" aria-label="Volumes">
        <span class="tabs-label">VOLUMES</span>
        <button v-for="id in packages" :key="id" class="tab" :class="{ selected: selectedPackage === id }" :aria-pressed="selectedPackage === id" @click="selectPackage(id)">Volume <span>{{ id }}</span></button>
      </nav>

      <section v-if="selectedPackage !== null" class="volume" aria-labelledby="volume-title">
        <div class="section-heading">
          <div><span class="eyebrow muted">CONTROLO DE SIMULAÇÃO</span><h2 id="volume-title">Volume <span class="mono">#{{ selectedPackage }}</span></h2></div>
          <button class="button secondary" @click="stopPackage">Parar este volume</button>
        </div>
        <div class="cards">
          <article v-for="row in rows" :key="row.sensor.id" class="sensor card" :class="{ running: isActive(row.sensor.id) }">
            <!-- Camadas decorativas: não interferem com os controlos do cartão. -->
            <div class="shine" aria-hidden="true"></div>
            <div class="background" aria-hidden="true">
              <span v-for="n in 10" :key="n" class="tile" :class="`tile-${n}`"></span>
              <span v-for="n in 3" :key="n" class="line" :class="`line-${n}`"></span>
            </div>
            <div class="card-content">
              <header class="sensor-head">
                <span class="sensor-icon" aria-hidden="true">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.65" stroke-linecap="round" stroke-linejoin="round">
                    <template v-if="row.sensor.type === 'TEMPERATURE'"><path d="M9 14.5V5a3 3 0 0 1 6 0v9.5a5 5 0 1 1-6 0Z M12 9v8"/><circle cx="12" cy="18" r="1"/></template>
                    <template v-else-if="row.sensor.type === 'PRESSURE'"><path d="M4 19a10 10 0 1 1 16 0H4Z M12 13l4-5 M5 13h2 M12 4v2 M17 13h2"/><circle cx="12" cy="13" r="1"/></template>
                    <template v-else-if="row.sensor.type === 'GPS'"><path d="M20 10c0 6-8 11-8 11S4 16 4 10a8 8 0 1 1 16 0Z"/><circle cx="12" cy="10" r="2.5"/></template>
                    <template v-else><path d="M2 12h5l3-8 4 16 3-8h5"/></template>
                  </svg>
                </span>
                <span class="state" :class="{ live: isActive(row.sensor.id), failed: stateOf(row.sensor.id)?.state === 'ERROR' }"><span class="state-dot"></span>{{ stateOf(row.sensor.id)?.state ?? 'STOPPED' }}</span>
              </header>
              <div class="sensor-title"><h3>{{ row.sensor.id }}</h3><span>{{ row.sensor.type }} <span class="separator">/</span> {{ row.sensor.status }}</span></div>
              <div class="reading"><span>ÚLTIMO VALOR SIMULADO</span><strong :class="{ 'gps-value': row.sensor.type === 'GPS' }">{{ formatReading(stateOf(row.sensor.id)?.lastReading) }}<small v-if="stateOf(row.sensor.id)?.lastReading && row.sensor.type !== 'GPS'">{{ row.sensor.type === 'TEMPERATURE' ? '°C' : row.sensor.type === 'PRESSURE' ? 'hPa' : 'g' }}</small></strong></div>

              <fieldset :disabled="isActive(row.sensor.id) || isBusy(row.sensor.id)">
                <legend>Configuração</legend>
                <div class="fields">
                  <template v-if="row.sensor.type === 'TEMPERATURE' || row.sensor.type === 'PRESSURE'">
                    <label>{{ row.sensor.type === 'TEMPERATURE' ? 'Temperatura base (°C)' : 'Pressão base (hPa)' }}<input v-model.number="row.config.base" type="number" step="any" /></label>
                    <label>Variação<input v-model.number="row.config.variation" type="number" min="0" step="any" /></label>
                  </template>
                  <template v-else-if="row.sensor.type === 'GPS'">
                    <label>Latitude inicial<input v-model.number="row.config.latitude" type="number" min="-90" max="90" step="any" /></label>
                    <label>Longitude inicial<input v-model.number="row.config.longitude" type="number" min="-180" max="180" step="any" /></label>
                  </template>
                  <label v-if="row.sensor.type !== 'ACCELERATION'" class="full">Intervalo (segundos)<input v-model.number="row.config.interval" type="number" min="1" step="1" /></label>
                  <p v-else class="manual-note full">Modo manual — sem temporizador. Ativa o simulador para gerar impactos.</p>
                </div>
              </fieldset>
              <div class="card-actions">
                <button class="button primary" :disabled="loading || isActive(row.sensor.id) || isBusy(row.sensor.id)" @click="prepareSimulation(row.sensor, row.config)"><span class="play-symbol" aria-hidden="true"></span>{{ row.sensor.type === 'ACCELERATION' ? 'Ativar simulador' : 'Iniciar' }}</button>
                <button class="button secondary" :disabled="!isActive(row.sensor.id)" @click="simulationM.stop(row.sensor.id)"><span class="stop-symbol" aria-hidden="true"></span>Parar</button>
              </div>
              <div v-if="row.sensor.type === 'ACCELERATION'" class="impact">
                <label>Intensidade (g)<input v-model.number="row.config.impact" type="number" min="0" step="0.1" /></label>
                <button class="button impact-button" :disabled="stateOf(row.sensor.id)?.state !== 'WAITING_IMPACT' || isBusy(row.sensor.id)" @click="generateImpact(row.sensor.id, row.config.impact)">Gerar impacto</button>
              </div>
              <p v-if="isBusy(row.sensor.id)" class="sensor-message" role="status">Pedido em curso…</p>
              <p v-if="stateOf(row.sensor.id)?.message" class="sensor-message">{{ stateOf(row.sensor.id)?.message }}</p>
            </div>
          </article>
        </div>
      </section>

      <section class="log" aria-labelledby="log-title">
        <div class="section-heading log-heading"><div><span class="eyebrow muted">TELEMETRIA / SESSÃO</span><h2 id="log-title">Registo de atividade</h2></div><span class="log-count">{{ events.length }} / 100 eventos</span></div>
        <div v-if="events.length === 0" class="log-empty"><span class="terminal-symbol" aria-hidden="true">&gt;_</span><p>A aguardar leituras. Os eventos aparecem aqui quando os sensores transmitem.</p></div>
        <ul v-else class="event-list" aria-label="Eventos recentes">
          <li v-for="event in events" :key="event.key"><span class="event-dot" :class="{ 'event-alert': event.message.includes('Alerta #'), 'event-ignored': event.message.includes('IGNORED') }"></span>{{ event.message }}</li>
        </ul>
      </section>
      <footer class="footer"><span>SMARTPACKAGING / SENSORLAB</span><span>Monitorização de volumes · Sessão local</span></footer>
    </div>
  </main>
</template>

<script setup lang="ts">
import { ref, computed, reactive, onMounted, onUnmounted } from 'vue';
import { SensorService } from '~/services/SensorService';
import { SimulationManager } from '~/services/SimulationManager';
import type { SimulationInfo, SimulationEvent } from '~/services/SimulationManager';
import { TemperatureSimulator } from '~/simulators/TemperatureSimulator';
import { PressureSimulator } from '~/simulators/PressureSimulator';
import { GPSSimulator } from '~/simulators/GPSSimulator';
import { AccelerationSimulator } from '~/simulators/AccelerationSimulator';
import type { SensorSimulator } from '~/simulators/SensorSimulator';
import type { SensorDTO, ReadingRequest } from '~/types/sensores';

interface SimulationConfig {
    base: number;
    variation: number;
    latitude: number;
    longitude: number;
    interval: number;
    impact: number;
}

const packages = ref<number[]>([]);
const selectedPackage = ref<number | null>(null);
const sensors = ref<SensorDTO[]>([]);
const simulations = ref<SimulationInfo[]>([]);
const configs = reactive(new Map<string, SimulationConfig>());
const events = ref<{ key: number; message: string }[]>([]);
const loading = ref(false);
const error = ref('');
let eventId = 0;
let disposed = false;

// O manager recebe o serviço e informa o Vue quando muda algum estado.
const sensorS = new SensorService();
const simulationM = new SimulationManager(sensorS, updateStates, addEvent);

function updateStates(): void {
    if (!disposed) simulations.value = simulationM.getSimulations();
}

function addEvent(event: SimulationEvent): void {
    if (disposed) return;
    const response = event.response;
    let result = event.error ?? 'Erro desconhecido';
    if (response?.status === 'IGNORED') {
        result = `IGNORED — ${response.reason}`;
    } else if (response?.status === 'RECORDED') {
        result = response.alertGenerated ? `Alerta #${response.alertId}` : 'RECORDED';
    }
    events.value.unshift({
        key: ++eventId,
        message: `${new Date().toLocaleTimeString()} — ${event.sensorId} — ${formatReading(event.reading)} — ${result}`
    });
    // Evita guardar um número ilimitado de mensagens.
    if (events.value.length > 100) events.value.pop();
}

function newConfig(sensor: SensorDTO): SimulationConfig {
    return {
        base: sensor.type === 'PRESSURE' ? 1013 : 20,
        variation: 2,
        latitude: 41.68,
        longitude: -6.66,
        interval: 5,
        impact: 5
    };
}

async function loadSensors(): Promise<void> {
    if (loading.value || disposed) return;
    loading.value = true;
    error.value = '';
    try {
        await simulationM.loadSensors();
        if (disposed) return;
        packages.value = simulationM.getPackageIds();
        const previous = selectedPackage.value;
        const next = previous !== null && packages.value.includes(previous)
            ? previous : packages.value[0] ?? null;
        selectPackage(next);
    } catch (e) {
        if (!disposed) error.value = String(e);
    } finally {
        if (!disposed) loading.value = false;
    }
}

function selectPackage(packageId: number | null): void {
    selectedPackage.value = packageId;
    sensors.value = packageId === null ? [] : simulationM.getSensorsByPackage(packageId);
    for (const sensor of sensors.value) {
        if (!configs.has(sensor.id)) configs.set(sensor.id, newConfig(sensor));
    }
}

// A lista é recalculada quando mudamos de tab.
const rows = computed(() => sensors.value.flatMap(sensor => {
    const config = configs.get(sensor.id);
    return config ? [{ sensor, config }] : [];
}));

function stateOf(id: string): SimulationInfo | undefined {
    return simulations.value.find(simulation => simulation.id === id);
}

function isActive(id: string): boolean {
    const state = stateOf(id)?.state;
    return state === 'RUNNING' || state === 'WAITING_IMPACT';
}

function isBusy(id: string): boolean {
    return stateOf(id)?.busy ?? false;
}

const activeCount = computed(() => simulations.value.filter(s =>
    s.state === 'RUNNING' || s.state === 'WAITING_IMPACT').length);

function prepareSimulation(sensor: SensorDTO, config: SimulationConfig): void {
    error.value = '';
    try {
        if (sensor.status !== 'ACTIVE') throw new Error('Sensor inativo');
        if (isActive(sensor.id) || isBusy(sensor.id)) return;
        if (sensor.type !== 'ACCELERATION' &&
            (!Number.isFinite(config.interval) || config.interval < 1)) {
            throw new Error('Intervalo mínimo: 1 segundo');
        }
        let simulator: SensorSimulator;
        switch (sensor.type) {
            case 'TEMPERATURE':
            case 'PRESSURE':
                if (!Number.isFinite(config.base) || !Number.isFinite(config.variation) || config.variation < 0) {
                    throw new Error('Valor base ou variação inválidos');
                }
                if (sensor.type === 'PRESSURE' && config.base - config.variation <= 0) {
                    throw new Error('A pressão simulada deve ser positiva');
                }
                simulator = sensor.type === 'TEMPERATURE'
                    ? new TemperatureSimulator(sensor.id, config.base, config.variation)
                    : new PressureSimulator(sensor.id, config.base, config.variation);
                break;
            case 'GPS':
                if (!Number.isFinite(config.latitude) || !Number.isFinite(config.longitude) ||
                    Math.abs(config.latitude) > 90 || Math.abs(config.longitude) > 180) {
                    throw new Error('Coordenadas GPS inválidas');
                }
                simulator = new GPSSimulator(sensor.id, config.latitude, config.longitude);
                break;
            case 'ACCELERATION':
                simulator = new AccelerationSimulator(sensor.id, 0);
                break;
            default:
                throw new Error('Tipo de sensor desconhecido');
        }
        simulationM.register(simulator, sensor.type);
        // Para a aceleração, start apenas entra no estado WAITING_IMPACT.
        simulationM.start(sensor.id, config.interval);
    } catch (e) {
        error.value = String(e);
    }
}

async function generateImpact(id: string, value: number): Promise<void> {
    error.value = '';
    try {
        await simulationM.triggerImpact(id, value);
    } catch (e) {
        if (!disposed) error.value = String(e);
    }
}

function stopPackage(): void {
    for (const sensor of sensors.value) simulationM.stop(sensor.id);
}

function formatReading(reading: ReadingRequest | null | undefined): string {
    if (!reading) return '—';
    if (typeof reading.numericValue === 'number') return reading.numericValue.toFixed(3);
    return `${reading.latitude?.toFixed(6)}, ${reading.longitude?.toFixed(6)}`;
}

onMounted(loadSensors);
onUnmounted(() => {
    disposed = true;
    simulationM.stopAll();
});
</script>

<style scoped>
/* Paleta local: a página escura não altera as outras rotas da aplicação. */
:global(body:has(.lab)) { margin: 0; background: #070808; }
.lab {
  --bg: #070808; --surface: #0e1010; --surface-2: #141717;
  --border: #242a28; --text: #edf2ef; --muted: #9aa8a2;
  --accent: #34d399; --green: #10b981; --danger: #fca5a5;
  min-height: 100vh; box-sizing: border-box; color: var(--text);
  font-family: Inter, ui-sans-serif, system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
  color-scheme: dark; font-size: 14px; line-height: 1.5;
  background: radial-gradient(ellipse at 75% -10%, #12322655 0%, transparent 40%), var(--bg);
  -webkit-font-smoothing: antialiased;
}
.lab *, .lab *::before, .lab *::after { box-sizing: border-box; }
.shell { max-width: 1440px; margin: auto; padding: 0 clamp(20px, 4vw, 64px); }
.top { min-height: 80px; display: flex; justify-content: space-between; align-items: center; gap: 20px; border-bottom: 1px solid var(--border); padding: 18px 0; }
.brand, .actions, .card-actions { display: flex; align-items: center; gap: 10px; }
.brand-icon { display: grid; place-items: center; width: 39px; height: 39px; border: 1px solid #20523d; background: #11291e; border-radius: 11px; color: var(--accent); flex: none; }
.brand-icon svg { width: 23px; height: 23px; }
.brand-name { font-size: 16px; font-weight: 720; letter-spacing: -.5px; }
.brand-caption { color: var(--muted); font-size: 12px; margin-left: 5px; }
.intro { padding: 42px 0 28px; }
.eyebrow { display: flex; align-items: center; gap: 8px; color: var(--accent); font-size: 10px; font-weight: 700; letter-spacing: .14em; }
.signal-dot { width: 7px; height: 7px; background: var(--accent); border-radius: 50%; display: inline-block; flex: none; box-shadow: 0 0 12px #10b98188; }
.signal-dot.idle { background: #77847e; box-shadow: none; }
.intro h1 { margin: 9px 0 7px; font-size: clamp(38px, 5vw, 60px); line-height: 1.05; letter-spacing: -.065em; font-weight: 750; }
.intro h1 span { color: var(--accent); }
.intro p { margin: 0; color: var(--muted); font-size: 14px; }
.stats { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 12px; margin-bottom: 32px; }
.stat { display: flex; flex-direction: column; min-width: 0; gap: 5px; background: linear-gradient(135deg, #121615, #0d0f0f); border: 1px solid var(--border); border-radius: 13px; padding: 18px 20px; }
.stat-label { color: var(--muted); font-size: 12px; font-weight: 500; }
.stat strong { font-size: 30px; line-height: 1.2; letter-spacing: -.045em; font-weight: 650; font-variant-numeric: tabular-nums; }
.stat .accent { color: var(--accent); }
.stat-hint { display: flex; align-items: center; gap: 7px; color: #84928c; font-size: 11px; }
.button { appearance: none; display: inline-flex; align-items: center; justify-content: center; gap: 7px; padding: 10px 15px; min-height: 40px; font: inherit; font-size: 12px; font-weight: 650; border: 1px solid transparent; border-radius: 8px; cursor: pointer; white-space: nowrap; transition: background .2s, border-color .2s, color .2s, box-shadow .2s; }
.button svg { width: 16px; height: 16px; flex: none; }
.secondary { background: #151917; border-color: #303833; color: #dce5df; }
.secondary:hover:not(:disabled) { background: #202823; border-color: #4a6657; color: #fff; }
.danger { background: #231415; border-color: #47282a; color: #f5a1a1; }
.danger:hover:not(:disabled) { background: #371c20; border-color: #a44f57; }
.primary { background: #10b981; color: #031810; border-color: #28c78d; box-shadow: 0 2px 14px #10b98115; }
.primary:hover:not(:disabled) { background: #34d399; box-shadow: 0 0 20px #10b98135; }
.button:disabled { cursor: not-allowed; opacity: .43; box-shadow: none; }
.button:focus-visible, .tab:focus-visible { outline: 2px solid var(--accent); outline-offset: 3px; }
.play-symbol { width: 0; height: 0; border-top: 5px solid transparent; border-bottom: 5px solid transparent; border-left: 8px solid currentColor; }
.stop-symbol { width: 9px; height: 9px; border-radius: 2px; background: currentColor; }
.tabs { display: flex; align-items: center; gap: 8px; overflow-x: auto; padding: 5px 2px 12px; border-bottom: 1px solid var(--border); scrollbar-width: thin; }
.tabs-label { color: #8a9991; font-size: 10px; letter-spacing: .12em; font-weight: 700; margin-right: 10px; }
.tab { border-radius: 7px; background: transparent; padding: 9px 15px; border: 1px solid transparent; color: var(--muted); white-space: nowrap; font: inherit; font-size: 13px; cursor: pointer; transition: .2s; }
.tab span, .mono { font-variant-numeric: tabular-nums; }
.tab:hover { background: #151a17; color: var(--text); }
.tab.selected { color: var(--accent); background: #10251c; border-color: #24553d; font-weight: 650; }
.section-heading { display: flex; align-items: center; justify-content: space-between; gap: 12px; margin: 25px 0 16px; }
.section-heading h2 { margin: 4px 0 0; font-size: 22px; font-weight: 650; letter-spacing: -.035em; }
.muted { color: #8a9991; }
.cards { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 16px; align-items: stretch; }
/* O brilho, os tiles e as linhas seguem o efeito de referência. */
.card { position: relative; isolation: isolate; overflow: hidden; min-width: 0; border: 1px solid #29302c; border-radius: 15px; background: linear-gradient(155deg, #141816, #0e1010 63%); transition: border-color .25s, box-shadow .25s; }
.card:hover, .card:focus-within { border-color: #38664e; box-shadow: 0 0 0 1px #10b98117, 0 12px 32px #0007, 0 0 28px #10b9810c; }
.card.running { border-color: #285841; }
.card .shine { position: absolute; z-index: 0; inset: 0; opacity: 0; transition: opacity .5s; overflow: hidden; pointer-events: none; }
.card .shine::before { content: ''; position: absolute; left: 50%; bottom: 55%; width: 150%; padding-bottom: 150%; transform: translateX(-50%); filter: blur(35px); background-image: conic-gradient(from 205deg at 50% 50%, transparent 0deg, #10b98145 25deg, rgba(52,211,153,.18) 295deg, transparent 360deg); }
.card .background { position: absolute; inset: 0; overflow: hidden; pointer-events: none; z-index: 0; mask-image: radial-gradient(circle at 60% 5%, black 0%, black 15%, transparent 65%); }
.card .tile { position: absolute; background-color: rgba(16,185,129,.075); opacity: 0; animation-duration: 8s; animation-iteration-count: infinite; }
.tile-1 { top:0;left:0;height:16%;width:25%; } .tile-2 { top:0;left:25%;height:16%;width:25%; } .tile-3 { top:0;left:50%;height:16%;width:25%; } .tile-4 { top:0;left:75%;height:16%;width:25%; }
.tile-5 { top:16%;left:0;height:16%;width:25%; } .tile-6 { top:16%;left:25%;height:16%;width:25%; } .tile-7 { top:16%;left:50%;height:16%;width:25%; } .tile-8 { top:16%;left:75%;height:16%;width:25%; }
.tile-9 { top:32%;left:25%;height:16%;width:25%; } .tile-10 { top:32%;left:50%;height:16%;width:25%; }
.card .tile-4, .card .tile-6, .card .tile-10 { animation-delay: -2s; } .card .tile-2, .card .tile-7 { animation-delay: -4s; } .card .tile-3, .card .tile-9 { animation-delay: -6s; }
@keyframes tile-flicker { 0%,12.5%,100% { opacity:1; } 25%,82.5% { opacity:0; } }
.card .line::before, .card .line::after { content: ''; position: absolute; background-color: #355444; transition: transform .35s; opacity: .48; }
.card .line::before { height: 1px; width: 100%; left: 0; transform: scaleX(0); transform-origin: right; }
.card .line::after { width: 1px; height: 100%; top: 0; transform: scaleY(0); transform-origin: top; }
.line-1::before { top:16%; } .line-1::after { left:25%; } .line-2::before { top:32%; } .line-2::after { left:50%; } .line-3::before { top:48%; } .line-3::after { left:75%; }
.card .line-1::before, .card .line-1::after { transition-delay:.3s; } .card .line-2::before, .card .line-2::after { transition-delay:.15s; }
.card:hover .shine, .card:focus-within .shine { opacity: 1; }
.card:hover .tile { animation-name: tile-flicker; }
.card:hover .line::before, .card:focus-within .line::before { transform:scaleX(1); } .card:hover .line::after, .card:focus-within .line::after { transform:scaleY(1); }
.card-content { position: relative; z-index: 1; padding: 21px; display: flex; flex-direction: column; height: 100%; }
.sensor-head { display:flex; align-items:center; justify-content:space-between; gap:8px; margin-bottom:15px; }
.sensor-icon { display:grid;place-items:center; width:42px;height:42px;border:1px solid #315240;border-radius:11px;background:#13291f;color:var(--accent); }
.sensor-icon svg { width:23px;height:23px; }
.state { display:inline-flex;align-items:center;gap:6px;border:1px solid #333b36;border-radius:999px;background:#191e1b;color:#aab8af;padding:4px 8px;font-size:9px;font-weight:700;letter-spacing:.045em;white-space:nowrap; }
.state-dot { width:6px;height:6px;border-radius:50%;background:currentColor; }
.state.live { color:#6ee7b7;background:#10271d;border-color:#285940; }
.state.live .state-dot { box-shadow:0 0 8px #34d39990; }
.state.failed { color:#fca5a5;background:#2c1719;border-color:#633337; }
.sensor-title h3 { margin:0;font-size:22px;line-height:1.2;letter-spacing:-.04em;font-weight:700; }
.sensor-title > span { display:block;margin-top:4px;color:#91a299;font-size:10px;font-weight:600;letter-spacing:.055em; }
.separator { color:#52675a;margin:0 3px; }
.reading { display:flex;flex-direction:column;gap:4px;border:1px solid #25332b;background:#090e0bc9;border-radius:9px;margin:17px 0;padding:13px 15px;min-height:77px; }
.reading > span { color:#93a69a;font-size:9px;letter-spacing:.09em;font-weight:650; }
.reading strong { font-family:ui-monospace,SFMono-Regular,Consolas,monospace;font-size:25px;font-weight:500;line-height:1.2;letter-spacing:-.055em;color:#d9f6e5;overflow-wrap:anywhere; }
.reading strong.gps-value { font-size:17px;letter-spacing:-.04em; }
.reading small { font-size:12px;color:#8ebca4;margin-left:7px;letter-spacing:0; }
fieldset { border:0;padding:0;margin:0 0 16px;min-width:0; }
legend { padding:0;margin-bottom:12px;color:#d8e2dc;font-size:12px;font-weight:650; }
.fields { display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:12px; }
.fields .full { grid-column:1/-1; }
label { display:flex;flex-direction:column;gap:6px;min-width:0;color:#aebbb3;font-size:11px;font-weight:500; }
input { width:100%;min-width:0;padding:9px 10px;min-height:39px;border:1px solid #303a33;border-radius:7px;background:#0a0e0c;color:#edf2ef;font:inherit;font-size:13px;font-variant-numeric:tabular-nums;transition:border-color .2s,box-shadow .2s; }
input:focus { outline:none;border-color:#34d399;box-shadow:0 0 0 3px #10b9811a; }
input:disabled { color:#74857b;background:#121714;cursor:not-allowed; }
.manual-note { font-size:12px;line-height:1.6;color:var(--muted);margin:0;min-height:46px; }
.card-actions { margin-top:auto; }
.card-actions .primary { flex:1; }
.impact { display:grid;grid-template-columns:minmax(0,1fr) auto;align-items:end;gap:10px;border-top:1px solid #29352e;margin-top:16px;padding-top:16px; }
.impact-button { background:#173127;border-color:#2b654b;color:#87e8b6; }
.impact-button:hover:not(:disabled) { background:#214d38;border-color:#45a573; }
.sensor-message { color:#aab8af;font-size:11px;margin:10px 0 0;overflow-wrap:anywhere; }
.notice,.empty-state { background:#101513;border:1px solid #2c3730;border-radius:10px;padding:16px;margin:18px 0;color:#c3d0c8; }
.notice.error { border-color:#643537;color:#fca5a5;background:#241517; }
.empty-state h2 { font-size:18px;margin:0 0 6px; }.empty-state p { margin:0 0 15px; }
.log { margin-top:32px;background:var(--surface);border:1px solid var(--border);border-radius:15px;overflow:hidden; }
.log-heading { padding:19px 22px;margin:0;border-bottom:1px solid var(--border); }
.log-count { color:var(--muted);font:11px ui-monospace,SFMono-Regular,Consolas,monospace;white-space:nowrap; }
.log-empty { min-height:105px;display:flex;align-items:center;justify-content:center;gap:14px;padding:22px;color:var(--muted);font-size:12px; }
.log-empty p { margin:0; }.terminal-symbol { font:18px ui-monospace,monospace;color:#6b9d82; }
.event-list { max-height:290px;overflow:auto;list-style:none;padding:0;margin:0;scrollbar-width:thin; }
.event-list li { display:flex;align-items:baseline;gap:10px;padding:11px 22px;border-bottom:1px solid #202723;font:11px/1.6 ui-monospace,SFMono-Regular,Consolas,monospace;color:#becdc4;overflow-wrap:anywhere; }
.event-list li:last-child { border-bottom:0; }.event-list li:nth-child(even) { background:#101513; }
.event-dot { width:6px;height:6px;border-radius:50%;background:#34d399;flex:none; }.event-alert { background:#fbbf24; }.event-ignored { background:#a1a1aa; }
.footer { display:flex;justify-content:space-between;gap:10px;padding:24px 0;color:#7a8980;font-size:10px;letter-spacing:.06em; }
@media (max-width: 1280px) { .cards { grid-template-columns:repeat(2,minmax(0,1fr)); } }
@media (max-width: 760px) { .stats { grid-template-columns:repeat(2,minmax(0,1fr)); } .top { align-items:flex-start;flex-wrap:wrap; }.brand-caption { display:none; }.intro { padding-top:30px; }.cards { gap:12px; }.card-content { padding:17px; } }
@media (max-width: 590px) { .shell { padding:0 16px; }.cards { grid-template-columns:1fr; }.stat { padding:14px; }.stat strong { font-size:25px; }.stat-hint { font-size:10px; }.header-actions { width:100%; }.header-actions .button { flex:1; }.section-heading { align-items:flex-start; }.section-heading h2 { font-size:20px; }.section-heading .button { font-size:11px;padding:8px 10px; }.footer { flex-direction:column; }.log-heading { padding:16px; }.log-empty { padding:18px; }.log-count { font-size:10px; } }
@media (prefers-reduced-motion: reduce) { .lab *, .lab *::before, .lab *::after { animation:none !important;transition:none !important; } }
</style>
