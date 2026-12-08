import type { SensorDTO, ReadingRequest, ReadingResponse } from '../types/sensores';

export class SensorService {
    constructor(private baseUrl = 'http://localhost:8080/SmartPackaging/api/v1') {}

    // Futuramente substituir fetch pelo ApiClient comum da Pessoa 3.
    private async request<T>(path: string, options?: RequestInit): Promise<T> {
        const response = await fetch(this.baseUrl + path, options);
        if (!response.ok) {
            const message = await response.text();
            throw new Error(`HTTP ${response.status}: ${message || response.statusText}`);
        }
        return await response.json() as T;
    }

    public getSensor(id: string): Promise<SensorDTO> {
        return this.request(`/sensors/${encodeURIComponent(id)}`);
    }

    public sendReading(id: string, reading: ReadingRequest): Promise<ReadingResponse> {
        return this.request(`/sensors/${encodeURIComponent(id)}/readings`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(reading)
        });
    }

    public getSensors(): Promise<SensorDTO[]> {
        return this.request('/sensors/active');
    }
}