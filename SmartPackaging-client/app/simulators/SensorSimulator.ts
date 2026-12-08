import type { ReadingRequest } from '../types/sensores';


export abstract class SensorSimulator {

    protected sensorId: string;

    private intervalId: ReturnType<typeof setInterval> | null = null;

    constructor(sensorId: string) {
        this.sensorId = sensorId;
    }

    public abstract generateReading(): ReadingRequest;

    public isRunning(): boolean {
        return this.intervalId !== null;
    }


    public getSensorId(): string {
        return this.sensorId;
    }

    public startTimer(
        timeout: number,
        onReading: (reading: ReadingRequest) => void
    ): void
    {
        if (this.intervalId !== null) {
            return;
        }

        this.intervalId = setInterval(() => {

            const reading = this.generateReading();

            onReading(reading)

        }, timeout);
    }

    public stopTimer(): void {

        if (this.intervalId !== null) {
            clearInterval(this.intervalId);
            this.intervalId = null;
        }
    }
}