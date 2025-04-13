import { Coordonnees } from './Coordonnees';

/**
 * Represents a stop in a transportation network.
 * 
 * @property name - The name of the stop.
 * @property latitude - The latitude coordinate of the stop.
 * @property longitude - The longitude coordinate of the stop.
 * @property connections - An optional array of connection identifiers associated with the stop.
 */
/**
 * Represents a stop with a name and coordinates.
 *
 * @interface Stop
 * @property {string} nomArret - The name of the stop.
 * @property {Coordonnees} coordonnees - The geographical coordinates of the stop.
 */
export interface Stop {
  nomArret: string;
  coordonnees: Coordonnees;
}