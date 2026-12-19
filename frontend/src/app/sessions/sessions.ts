import { Component } from "@angular/core";
import { RecordManager } from "../record-manager/record-manager";
@Component({
  selector: "app-sessions",
  standalone: true,
  imports: [RecordManager],
  templateUrl: "./sessions.html",
  styleUrl: "./sessions.css",
})
export class Sessions {}
