import { Injectable } from "@angular/core";
import { HttpClient } from "@angular/common/http";
export type RecordData = { [key: string]: string | number | null | undefined };
export interface EventData extends RecordData {
  eventId: number;
  eventName: string;
  eventCode: string;
  eventStatus: string;
  startDate: string;
  endDate: string;
}
export interface SessionData extends RecordData {
  sessionId: number;
  eventId: number;
  venueId: number;
  speakerId: number;
  sessionCapacity: number;
}
export interface RegistrationData extends RecordData {
  registrationId: number;
  eventId: number;
  registrationStatus: string;
}
@Injectable({ providedIn: "root" })
export class ApiService {
  constructor(private http: HttpClient) {}
  list(resource: string) {
    return this.http.get<RecordData[]>("/api/" + resource);
  }
  get(resource: string, id: number) {
    return this.http.get<RecordData>("/api/" + resource + "/" + id);
  }
  create(resource: string, data: RecordData) {
    return this.http.post<RecordData>("/api/" + resource, data);
  }
  update(resource: string, id: number, data: RecordData) {
    return this.http.put<RecordData>("/api/" + resource + "/" + id, data);
  }
  delete(resource: string, id: number) {
    return this.http.delete<void>("/api/" + resource + "/" + id);
  }
}
