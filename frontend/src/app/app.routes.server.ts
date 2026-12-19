import { RenderMode, ServerRoute } from '@angular/ssr';

/**
 * Every page shows live data from the API (fields, bookings, sensor values),
 * so pages are rendered in the browser rather than pre-rendered at build time.
 */
export const serverRoutes: ServerRoute[] = [
  { path: '**', renderMode: RenderMode.Client }
];
