import { Component } from "@angular/core";
import { RecordManager } from "../record-manager/record-manager";
@Component({
  selector: "app-venues",
  standalone: true,
  imports: [RecordManager],
  templateUrl: "./venues.html",
  styleUrl: "./venues.css",
})
export class Venues {}
