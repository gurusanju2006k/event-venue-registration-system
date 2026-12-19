import { Component } from "@angular/core";
import { RecordManager } from "../record-manager/record-manager";
@Component({
  selector: "app-registrations",
  standalone: true,
  imports: [RecordManager],
  templateUrl: "./registrations.html",
  styleUrl: "./registrations.css",
})
export class Registrations {}
