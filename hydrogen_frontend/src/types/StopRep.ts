import { StopEntry } from './StopEntry';

/**
 * Représente un arrêt avec des connexions.
 * Cette interface étend StopEntry pour inclure des connexions.
 */
export interface StopRep extends StopEntry {
  /** Ensemble des connexions de l'arrêt */
  connections?: string[];
}