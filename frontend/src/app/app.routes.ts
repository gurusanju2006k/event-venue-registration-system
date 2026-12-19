import { Routes } from "@angular/router";
import { Dashboard } from "./dashboard/dashboard";
import { Venues } from "./venues/venues";
import { Events } from "./events/events";
import { Speakers } from "./speakers/speakers";
import { Sessions } from "./sessions/sessions";
import { Registrations } from "./registrations/registrations";
export const routes: Routes = [
  { path: "", component: Dashboard },
  { path: "venues", component: Venues },
  { path: "events", component: Events },
  { path: "speakers", component: Speakers },
  { path: "sessions", component: Sessions },
  { path: "registrations", component: Registrations },
  { path: "**", redirectTo: "" },
];
