import { Coordonnees } from './Coordonnees';

/**
 * Représente un arrêt de transport en commun.
 * 
 * @interface Stop
 * @property {string} nomArret - Le nom de l'arrêt.
 * @property {Coordonnees} coordonnees - Les coordonnées GPS de l'arrêt.
 */
export interface Stop {
  nomArret: string;
  coordonnees: Coordonnees;
}
