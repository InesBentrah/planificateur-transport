/**
 * Représente un arrêt de transport en commun.
 * Cette interface stocke les informations essentielles d'un arrêt :
 * son nom et ses coordonnées GPS.
 */
export interface StopEntry {
  /** Nom de l'arrêt */
  lname: string;
  /** Longitude de l'arrêt en degrés */
  longitude: number;
  /** Latitude de l'arrêt en degrés */
  latitude: number;
}