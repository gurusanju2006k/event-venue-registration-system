import { Component, Input, OnInit } from "@angular/core";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { forkJoin } from "rxjs";
import { ApiService, RecordData } from "../api.service";
interface Field {
  name: string;
  label: string;
  type: string;
  required?: boolean;
  options?: string[];
  reference?: string;
  max?: number;
  hint?: string;
}
interface Config {
  title: string;
  singular: string;
  id: string;
  description: string;
  fields: Field[];
}
const text = (
  name: string,
  label: string,
  max: number,
  required = true,
): Field => ({ name, label, type: "text", required, max });
const numeric = (name: string, label: string): Field => ({
  name,
  label,
  type: "number",
  required: true,
});
const date = (name: string, label: string, type = "date"): Field => ({
  name,
  label,
  type,
  required: true,
});
const select = (name: string, label: string, options: string[]): Field => ({
  name,
  label,
  type: "select",
  required: true,
  options,
});
const ref = (name: string, label: string, reference: string): Field => ({
  name,
  label,
  type: "reference",
  required: true,
  reference,
});
const configs: { [key: string]: Config } = {
  venues: {
    title: "Venues",
    singular: "venue",
    id: "venueId",
    description: "Your spaces, ready for the next big idea.",
    fields: [
      text("venueCode", "Venue code", 30),
      text("venueName", "Venue name", 100),
      text("address", "Public venue address", 200),
      text("city", "City", 100),
      numeric("capacity", "Venue capacity"),
      text("facilities", "Facilities", 2000, false),
    ],
  },
  speakers: {
    title: "Speakers",
    singular: "speaker",
    id: "speakerId",
    description: "Manage your anonymous speaker directory.",
    fields: [
      text("speakerCode", "Speaker code (auto-generated if blank)", 30, false),
      text("organisation", "Organisation", 100),
      text("expertise", "Expertise", 500),
    ],
  },
  events: {
    title: "Events",
    singular: "event",
    id: "eventId",
    description: "Create and manage every event in your calendar.",
    fields: [
      text("eventCode", "Event code", 30),
      text("eventName", "Event name", 100),
      text("eventType", "Event type", 100),
      date("startDate", "Start date"),
      date("endDate", "End date"),
      select("eventStatus", "Event status", [
        "PLANNED",
        "OPEN",
        "COMPLETED",
        "CANCELLED",
      ]),
      text("description", "Description", 2000, false),
    ],
  },
  sessions: {
    title: "Session timetable",
    singular: "session",
    id: "sessionId",
    description: "Bring your events to life, one session at a time.",
    fields: [
      ref("eventId", "Event", "events"),
      text("sessionTitle", "Session title", 150),
      ref("venueId", "Venue", "venues"),
      ref("speakerId", "Speaker", "speakers"),
      date("startDateTime", "Starts", "datetime-local"),
      date("endDateTime", "Ends", "datetime-local"),
      numeric("sessionCapacity", "Session capacity"),
    ],
  },
  registrations: {
    title: "Registrations",
    singular: "registration",
    id: "registrationId",
    description: "Keep track of anonymous attendee registrations.",
    fields: [
      ref("eventId", "Event", "events"),
      text(
        "attendeeCode",
        "Attendee code (auto-generated if blank)",
        50,
        false,
      ),
      date("registrationDate", "Registration date"),
      select("registrationStatus", "Registration status", [
        "ACTIVE",
        "CANCELLED",
      ]),
    ],
  },
};
@Component({
  selector: "app-record-manager",
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: "./record-manager.html",
  styleUrl: "./record-manager.css",
})
export class RecordManager implements OnInit {
  @Input({ required: true }) resource = "";
  rows: RecordData[] = [];
  all: { [key: string]: RecordData[] } = {};
  form: RecordData = {};
  editing: number | null = null;
  details: RecordData | null = null;
  query = "";
  statusFilter = "";
  message = "";
  error = "";
  loading = true;
  saving = false;
  showForm = false;
  constructor(private api: ApiService) {}
  get config() {
    return configs[this.resource];
  }
  get visible() {
    const search = this.query.trim().toLowerCase();
    return this.rows.filter((row) => {
      const text =
        Object.values(row).join(" ") +
        " " +
        this.referenceLabel("events", row["eventId"]) +
        " " +
        this.referenceLabel("venues", row["venueId"]) +
        " " +
        this.referenceLabel("speakers", row["speakerId"]);
      return (
        text.toLowerCase().includes(search) &&
        (!this.statusFilter || row["registrationStatus"] === this.statusFilter)
      );
    });
  }
  ngOnInit() {
    this.load();
  }
  load() {
    this.loading = true;
    forkJoin({
      venues: this.api.list("venues"),
      events: this.api.list("events"),
      speakers: this.api.list("speakers"),
      sessions: this.api.list("sessions"),
      registrations: this.api.list("registrations"),
    }).subscribe({
      next: (data) => {
        this.all = data;
        this.rows = [...data[this.resource as keyof typeof data]];
        if (this.resource === "sessions")
          this.rows.sort((a, b) =>
            String(a["startDateTime"]).localeCompare(
              String(b["startDateTime"]),
            ),
          );
        this.loading = false;
        if (this.details) {
          this.details =
            this.rows.find(
              (r) => r[this.config.id] === this.details?.[this.config.id],
            ) || null;
        }
      },
      error: (e) => {
        this.loading = false;
        this.error =
          e.error?.message ||
          "Could not load data. Make sure the backend and MySQL are running.";
      },
    });
  }
  referenceLabel(resource: string, value: unknown) {
    const ids: { [key: string]: string } = {
      events: "eventId",
      venues: "venueId",
      speakers: "speakerId",
    };
    const item = (this.all[resource] || []).find(
      (r) => Number(r[ids[resource]]) === Number(value),
    );
    if (!item) return value ? `#${value}` : "—";
    if (resource === "events")
      return `${item["eventCode"]} · ${item["eventName"]}`;
    if (resource === "venues")
      return `${item["venueCode"]} · ${item["venueName"]}`;
    return `${item["speakerCode"]} · ${item["organisation"]}`;
  }
  display(row: RecordData, field: Field) {
    const value = row[field.name];
    return field.reference
      ? this.referenceLabel(field.reference, value)
      : (value ?? "—");
  }
  startNew() {
    this.form = {};
    this.editing = null;
    this.showForm = true;
    this.details = null;
    this.message = "";
    this.error = "";
    if (this.resource === "registrations") {
      const d = new Date();
      this.form["registrationDate"] =
        d.getFullYear() +
        "-" +
        String(d.getMonth() + 1).padStart(2, "0") +
        "-" +
        String(d.getDate()).padStart(2, "0");
      this.form["registrationStatus"] = "ACTIVE";
    }
    if (this.resource === "events") this.form["eventStatus"] = "PLANNED";
  }
  edit(row: RecordData) {
    this.form = { ...row };
    this.editing = Number(row[this.config.id]);
    this.showForm = true;
    this.details = null;
    this.error = "";
    this.message = "";
    window.scrollTo({ top: 0, behavior: "smooth" });
  }
  save() {
    this.error = "";
    this.message = "";
    this.saving = true;
    const request =
      this.editing === null
        ? this.api.create(this.resource, this.form)
        : this.api.update(this.resource, this.editing, this.form);
    request.subscribe({
      next: () => {
        this.saving = false;
        this.showForm = false;
        this.form = {};
        this.message = "Saved successfully.";
        this.load();
      },
      error: (e) => {
        this.saving = false;
        this.error = e.error?.message || "Could not save this record.";
      },
    });
  }
  remove(row: RecordData) {
    if (!confirm("Delete this " + this.config.singular + "?")) return;
    this.error = "";
    this.api.delete(this.resource, Number(row[this.config.id])).subscribe({
      next: () => {
        this.details = null;
        this.message = "Deleted successfully.";
        this.load();
      },
      error: (e) =>
        (this.error = e.error?.message || "Could not delete this record."),
    });
  }
  cancel(row: RecordData) {
    if (!confirm("Cancel this registration?")) return;
    this.error = "";
    this.api
      .update("registrations", Number(row["registrationId"]), {
        ...row,
        registrationStatus: "CANCELLED",
      })
      .subscribe({
        next: () => {
          this.message = "Registration cancelled.";
          this.load();
        },
        error: (e) =>
          (this.error =
            e.error?.message || "Could not cancel this registration."),
      });
  }
  eventSessions(row: RecordData) {
    return (this.all["sessions"] || [])
      .filter((s) => s["eventId"] === row["eventId"])
      .sort((a, b) =>
        String(a["startDateTime"]).localeCompare(String(b["startDateTime"])),
      );
  }
  eventCapacity(row: RecordData) {
    return this.eventSessions(row).reduce(
      (n, s) => n + Number(s["sessionCapacity"]),
      0,
    );
  }
  eventActive(row: RecordData) {
    return (this.all["registrations"] || []).filter(
      (r) =>
        r["eventId"] === row["eventId"] && r["registrationStatus"] === "ACTIVE",
    ).length;
  }
  exportCsv() {
    const columns = [this.config.id, ...this.config.fields.map((f) => f.name)];
    const quote = (s: unknown) =>
      '"' + String(s ?? "").replace(/"/g, '""') + '"';
    const csv = [
      columns.map(quote).join(","),
      ...this.visible.map((row) => columns.map((c) => quote(row[c])).join(",")),
    ].join("\r\n");
    const link = document.createElement("a");
    const url = URL.createObjectURL(
      new Blob([csv], { type: "text/csv;charset=utf-8" }),
    );
    link.href = url;
    link.download = "registrations.csv";
    link.click();
    URL.revokeObjectURL(url);
  }
}
