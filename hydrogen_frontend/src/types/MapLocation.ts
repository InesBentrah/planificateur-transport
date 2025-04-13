import { LatLngExpression } from 'leaflet';

/**
 * Représente un emplacement sur une carte.
 * 
 * @interface MapLocation
 * @property {number} id - Identifiant unique de l'emplacement.
 * @property {LatLngExpression} position - Coordonnées géographiques de l'emplacement.
 * @property {string} name - Nom de l'emplacement.
 * @property {string} description - Description brève de l'emplacement.
 */
export interface MapLocation {
  id: number;
  position: LatLngExpression;
  name: string;
  description: string;
}
