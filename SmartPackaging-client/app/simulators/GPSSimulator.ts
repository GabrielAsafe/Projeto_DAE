import { SensorSimulator } from "./SensorSimulator";

export class GPSSimulator extends SensorSimulator {

    constructor(
        id: string,
        private latitude: number,
        private longitude: number
    ) {
        super(id);
    }

    public generateReading(): {
        latitude: number;
        longitude: number;
    } {

        this.latitude += (Math.random() - 0.5) * 0.001;
        this.longitude += (Math.random() - 0.5) * 0.001;
        //como simula movimento os valores vão a mudar gradualmente aos poucos

        this.latitude = Math.max(
            -90,
            Math.min(90, this.latitude)
        );

        this.longitude = Math.max(
            -180,
            Math.min(180, this.longitude)
        );

        return {
            latitude: this.latitude,
            longitude: this.longitude
        };
    }
}