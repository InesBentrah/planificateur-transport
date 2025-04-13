/**
 * Représente les coordonnées GPS d'un point sur la Terre.
 * 
 * @interface Coordonnees
 * @property {number} latitude - La latitude en degrés.
 * @property {number} longitude - La longitude en degrés.
 */
export interface Coordonnees {
  latitude: number;
  longitude: number;
}