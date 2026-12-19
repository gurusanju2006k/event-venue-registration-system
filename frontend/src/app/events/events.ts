import { Component } from "@angular/core";
import { RecordManager } from "../record-manager/record-manager";
@Component({
  selector: "app-events",
  standalone: true,
  imports: [RecordManager],
  templateUrl: "./events.html",
  styleUrl: "./events.css",
})
export class Events {}
