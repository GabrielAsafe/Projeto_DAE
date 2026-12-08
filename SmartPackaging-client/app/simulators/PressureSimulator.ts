import { SensorSimulator } from "./SensorSimulator";

export class PressureSimulator extends SensorSimulator {

    constructor(
        id: string,
        private hPa: number,
        private variation: number
    ) {
        super(id);
    }

    public generateReading(): { numericValue: number } {

        const value = this.hPa +
            (Math.random() * 2 - 1) * this.variation;
        // mesma coisa da temperatura

        return {
            numericValue: value
        };
    }
}