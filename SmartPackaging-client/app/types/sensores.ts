export type SensorType = 'TEMPERATURE' | 'PRESSURE' | 'ACCELERATION' | 'GPS'
export type SensorStatus = 'ACTIVE' | 'INACTIVE'
export type MeasureType = 'CELSIUS' | 'HPA' | 'G' | 'DEGREES'

export type ReadingRequest = | { numericValue: number; latitude?: never; longitude?: never }
    | { latitude: number; longitude: number; numericValue?: never }

export type SensorReading = ReadingRequest & {
    id: number; sensorId: string; type: SensorType
    unit: MeasureType; receivedAt: string
}

export interface SensorDTO {
    id: string; type: SensorType; status: SensorStatus
    packageId: number; activatedAt: string;
    deactivatedAt: string | null
    lastReading: SensorReading | null
}

export type ReadingResponse =
    | { status: 'RECORDED'; readingId: number; sensorId: string
    receivedAt: string; alertGenerated: boolean; alertId: number | null }
    | { status: 'IGNORED'; readingId: null; sensorId: string
    reason: 'SENSOR_INACTIVE' | 'PACKAGE_DELIVERED'
    alertGenerated: false; alertId: null }

export interface ReadingHistory {
    sensorId: string; page: number; size: number; total: number
    readings: SensorReading[]
}