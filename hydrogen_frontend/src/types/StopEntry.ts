/**
 * Représente les informations de base d'un arrêt de transport en commun.
 * 
 * @interface StopEntry
 * @property {string} lname - Nom de l'arrêt.
 * @property {number} longitude - Longitude de l'arrêt en degrés.
 * @property {number} latitude - Latitude de l'arrêt en degrés.
 */
export interface StopEntry {
  lname: string;
  longitude: number;
  latitude: number;
}