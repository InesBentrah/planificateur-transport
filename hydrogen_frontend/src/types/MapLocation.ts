import { LatLngExpression } from 'leaflet';

/**
 * Represents a location on a map.
 * 
 * @interface MapLocation
 * 
 * @property {number} id - A unique identifier for the map location.
 * @property {LatLngExpression} position - The geographical coordinates of the location.
 * @property {string} name - The name of the location.
 * @property {string} description - A brief description of the location.
 */
export interface MapLocation {
  id: number;
  position: LatLngExpression;
  name: string;
  description: string;
}
