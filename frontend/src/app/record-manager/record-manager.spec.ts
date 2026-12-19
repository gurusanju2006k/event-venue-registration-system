import { TestBed } from "@angular/core/testing";
import { provideHttpClient } from "@angular/common/http";
import {
  provideHttpClientTesting,
  HttpTestingController,
} from "@angular/common/http/testing";
import { RecordManager } from "./record-manager";
describe("RecordManager", () => {
  it("searches and filters registrations by status", () => {
    TestBed.configureTestingModule({
      imports: [RecordManager],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(RecordManager);
    fixture.componentInstance.resource = "registrations";
    fixture.detectChanges();
    const http = TestBed.inject(HttpTestingController);
    for (const key of ["venues", "events", "speakers", "sessions"])
      http.expectOne("/api/" + key).flush([]);
    http.expectOne("/api/registrations").flush([
      {
        registrationId: 1,
        eventId: 1,
        attendeeCode: "ATT-001",
        registrationStatus: "ACTIVE",
      },
      {
        registrationId: 2,
        eventId: 1,
        attendeeCode: "ATT-002",
        registrationStatus: "CANCELLED",
      },
    ]);
    fixture.componentInstance.query = "ATT-001";
    expect(fixture.componentInstance.visible.length).toBe(1);
    fixture.componentInstance.query = "";
    fixture.componentInstance.statusFilter = "CANCELLED";
    expect(fixture.componentInstance.visible.length).toBe(1);
    http.verify();
  });
});
