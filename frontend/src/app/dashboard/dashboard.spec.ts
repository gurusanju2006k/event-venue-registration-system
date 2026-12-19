import { TestBed } from "@angular/core/testing";
import { provideHttpClient } from "@angular/common/http";
import {
  provideHttpClientTesting,
  HttpTestingController,
} from "@angular/common/http/testing";
import { provideRouter } from "@angular/router";
import { Dashboard } from "./dashboard";
describe("Dashboard", () => {
  it("calculates seats from sessions and active registrations", () => {
    TestBed.configureTestingModule({
      imports: [Dashboard],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
      ],
    });
    const fixture = TestBed.createComponent(Dashboard);
    fixture.detectChanges();
    const http = TestBed.inject(HttpTestingController);
    http
      .expectOne("/api/events")
      .flush([
        {
          eventId: 1,
          eventName: "Ideas",
          startDate: "2027-03-01",
          endDate: "2027-03-01",
          eventStatus: "OPEN",
        },
      ]);
    http.expectOne("/api/sessions").flush([{ eventId: 1, sessionCapacity: 2 }]);
    http.expectOne("/api/registrations").flush([
      { eventId: 1, registrationStatus: "ACTIVE" },
      { eventId: 1, registrationStatus: "CANCELLED" },
    ]);
    http.expectOne("/api/venues").flush([]);
    fixture.detectChanges();
    expect(fixture.componentInstance.capacity(1)).toBe(2);
    expect(fixture.componentInstance.active(1)).toBe(1);
    http.verify();
  });
});
