import { Component } from "@angular/core";
import { RecordManager } from "../record-manager/record-manager";
@Component({
  selector: "app-speakers",
  standalone: true,
  imports: [RecordManager],
  templateUrl: "./speakers.html",
  styleUrl: "./speakers.css",
})
export class Speakers {}
