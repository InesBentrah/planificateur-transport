/**
 * Represents a stop in a transportation network.
 * 
 * @property name - The name of the stop.
 * @property latitude - The latitude coordinate of the stop.
 * @property longitude - The longitude coordinate of the stop.
 * @property connections - An optional array of connection identifiers associated with the stop.
 */
export interface Stop {
  lname: string;
  latitude: number;
  longitude: number;
  connections?: string[];
}