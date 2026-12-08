import { SensorSimulator } from "./SensorSimulator";

export class AccelerationSimulator extends SensorSimulator {

    constructor(
        id: string,
        private acceleration: number
    ) {
        super(id);
    }

    public generateReading(): { numericValue: number } {
        return {
            numericValue: this.acceleration
        };
    }

    public simulateImpact(g: number): { numericValue: number } {

        this.acceleration = g;

        return this.generateReading();
    }
}