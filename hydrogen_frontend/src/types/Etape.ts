import { Stop } from './Stop';

/**
 * Représente une étape dans un itinéraire de transport en commun.
 * 
 * @interface Etape
 * @property {Stop} stop - L'arrêt associé à cette étape.
 * @property {string | null} ligne - Le nom de la ligne de transport associée à cette étape.
 */
export interface Etape {
  stop: Stop;
  ligne: string | null;
  color: string | null;
}
