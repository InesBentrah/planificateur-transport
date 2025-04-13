import { StopEntry } from './StopEntry';

/**
 * Représente un arrêt avec ses connexions à d'autres arrêts.
 * Étend l'interface StopEntry.
 * 
 * @interface StopRep
 * @extends {StopEntry}
 * @property {string[]} [connections] - Liste des connexions de l'arrêt.
 */
export interface StopRep extends StopEntry {
  connections?: string[];
}