import { SensorSimulator } from '../simulators/SensorSimulator';
import { AccelerationSimulator } from '../simulators/AccelerationSimulator';
import { SensorService } from './SensorService';
import type { ReadingRequest, ReadingResponse, SensorType, SensorDTO } from '../types/sensores';

export type SimulationState = 'RUNNING' | 'STOPPED' | 'WAITING_IMPACT' | 'ERROR';

export interface SimulationInfo {
    id: string;
    type: SensorType;
    state: SimulationState;
    busy: boolean;
    lastReading: ReadingRequest | null;
    message: string;
}

export interface SimulationEvent {
    sensorId: string;
    reading: ReadingRequest;
    response?: ReadingResponse;
    error?: string;
}

export class SimulationManager {
    private sensors: SensorDTO[] = [];
    private simulators = new Map<string, SensorSimulator>();
    private states = new Map<string, SimulationInfo>();

    constructor(
        private sensorService: SensorService,
        private onChange: () => void = () => {},
        private onEvent: (event: SimulationEvent) => void = () => {}
    ) {}

    public async loadSensors(): Promise<void> {
        this.sensors = await this.sensorService.getSensors();
        const available = new Set(this.sensors.map(sensor => sensor.id));
        // Um sensor que deixou de estar disponível não deve continuar a transmitir.
        for (const id of this.simulators.keys()) {
            if (!available.has(id)) this.stop(id);
        }
    }

    public getSensors(): SensorDTO[] {
        return [...this.sensors];
    }

    public getPackageIds(): number[] {
        return [...new Set(this.sensors.map(sensor => sensor.packageId))]
            .sort((a, b) => a - b);
    }

    public getSensorsByPackage(packageId: number): SensorDTO[] {
        return this.sensors.filter(sensor => sensor.packageId === packageId);
    }

    public register(simulator: SensorSimulator, type: SensorType): void {
        const id = simulator.getSensorId();
        const previous = this.states.get(id);
        if (previous?.busy || previous?.state === 'WAITING_IMPACT' || this.isRunning(id)) {
            throw new Error('Para a simulação e aguarda o pedido atual antes de reconfigurar.');
        }
        this.simulators.set(id, simulator);
        this.states.set(id, {
            id, type, state: 'STOPPED', busy: false,
            lastReading: null, message: ''
        });
        this.onChange();
    }

    public getSimulations(): SimulationInfo[] {
        // Devolver cópias permite ao Vue atualizar a interface sem tornar a classe reativa.
        return Array.from(this.states.values(), state => ({ ...state }));
    }

    public isRunning(id: string): boolean {
        return this.simulators.get(id)?.isRunning() ?? false;
    }

    public start(id: string, interval: number): void {
        const simulator = this.simulators.get(id);
        const state = this.states.get(id);
        if (!simulator || !state) throw new Error('Simulador inexistente');
        if (state.busy) throw new Error('Ainda existe um pedido em curso');
        if (state.state === 'RUNNING' || state.state === 'WAITING_IMPACT') return;
        if (simulator instanceof AccelerationSimulator) {
            state.state = 'WAITING_IMPACT';
        } else {
            if (!Number.isFinite(interval) || interval <= 0) throw new Error('Intervalo inválido');
            simulator.startTimer(1000 * interval, (reading) => {
                // Não permitir pedidos sobrepostos para o mesmo sensor.
                if (!state.busy && state.state === 'RUNNING') {
                    void this.sendReading(id, reading);
                }
            });
            state.state = 'RUNNING';
        }
        state.message = '';
        this.onChange();
    }

    public stop(id: string): void {
        this.simulators.get(id)?.stopTimer();
        const state = this.states.get(id);
        if (state) state.state = 'STOPPED';
        // Um pedido já enviado pode ainda chegar ao servidor; não reinicia o timer.
        this.onChange();
    }

    public stopAll(): void {
        for (const id of this.simulators.keys()) this.stop(id);
    }

    public async triggerImpact(id: string, g: number): Promise<void> {
        const simulator = this.simulators.get(id);
        const state = this.states.get(id);
        if (!(simulator instanceof AccelerationSimulator) || !state) {
            throw new Error('Simulador de aceleração inexistente');
        }
        if (state.state !== 'WAITING_IMPACT') throw new Error('Ativa primeiro o simulador');
        if (state.busy) throw new Error('Ainda existe um pedido em curso');
        if (!Number.isFinite(g) || g < 0) throw new Error('Intensidade inválida');
        // Modo de teste: aceita também valores abaixo/iguais ao limiar.
        // O backend é a autoridade sobre a criação de alertas.
        await this.sendReading(id, simulator.simulateImpact(g));
    }

    private async sendReading(id: string, reading: ReadingRequest): Promise<void> {
        const state = this.states.get(id);
        if (!state || state.busy) return;
        state.busy = true;
        this.onChange();
        try {
            const response = await this.sensorService.sendReading(id, reading);
            state.lastReading = reading;
            if (response.status === 'IGNORED') {
                this.stop(id);
                state.message = response.reason;
            } else {
                state.message = response.alertGenerated
                    ? `Alerta #${response.alertId}` : 'RECORDED';
            }
            this.onEvent({ sensorId: id, reading, response });
        } catch (error) {
            this.stop(id);
            state.state = 'ERROR';
            state.message = error instanceof Error ? error.message : String(error);
            this.onEvent({ sensorId: id, reading, error: state.message });
        } finally {
            state.busy = false;
            this.onChange();
        }
    }
}