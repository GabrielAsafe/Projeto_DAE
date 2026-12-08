import { SensorSimulator } from "./SensorSimulator";

export class TemperatureSimulator extends SensorSimulator {

    private temperature: number;
    private variation: number;

    constructor(
        id: string,
        temperature: number,
        variation: number
    ) {
        super(id);

        this.temperature = temperature;
        this.variation = variation;
    }

    public generateReading(): { numericValue: number } {

        const value = this.temperature +
            (Math.random() * 2 - 1) * this.variation;
        //  valores entre -1 e 1   * qualquer que seja a variação

        return {
            numericValue: value
        };
    }
}