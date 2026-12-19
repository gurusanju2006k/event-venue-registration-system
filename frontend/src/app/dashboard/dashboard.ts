import { Component, OnInit } from "@angular/core";
import { CommonModule } from "@angular/common";
import { RouterLink } from "@angular/router";
import { forkJoin } from "rxjs";
import { ApiService, RecordData } from "../api.service";
@Component({
  selector: "app-dashboard",
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: "./dashboard.html",
  styleUrl: "./dashboard.css",
})
export class Dashboard implements OnInit {
  events: RecordData[] = [];
  sessions: RecordData[] = [];
  registrations: RecordData[] = [];
  venues: RecordData[] = [];
  loading = true;
  error = "";
  constructor(private api: ApiService) {}
  ngOnInit() {
    forkJoin({
      events: this.api.list("events"),
      sessions: this.api.list("sessions"),
      registrations: this.api.list("registrations"),
      venues: this.api.list("venues"),
    }).subscribe({
      next: (data) => {
        this.events = data.events.sort(
          (a, b) =>
            String(a["startDate"]).localeCompare(String(b["startDate"])) ||
            String(a["eventName"]).localeCompare(String(b["eventName"])),
        );
        this.sessions = data.sessions;
        this.registrations = data.registrations;
        this.venues = data.venues;
        this.loading = false;
      },
      error: (e) => {
        this.error =
          e.error?.message ||
          "Could not connect to the backend. Check that it is running.";
        this.loading = false;
      },
    });
  }
  capacity(id: unknown) {
    return this.sessions
      .filter((s) => s["eventId"] === id)
      .reduce((n, s) => n + Number(s["sessionCapacity"]), 0);
  }
  active(id: unknown) {
    return this.registrations.filter(
      (r) => r["eventId"] === id && r["registrationStatus"] === "ACTIVE",
    ).length;
  }
  get activeTotal() {
    return this.registrations.filter(
      (r) => r["registrationStatus"] === "ACTIVE",
    ).length;
  }
  get upcoming() {
    const today = new Date();
    const date =
      today.getFullYear() +
      "-" +
      String(today.getMonth() + 1).padStart(2, "0") +
      "-" +
      String(today.getDate()).padStart(2, "0");
    return this.events.filter(
      (e) => String(e["endDate"]) >= date && e["eventStatus"] !== "CANCELLED",
    );
  }
}
