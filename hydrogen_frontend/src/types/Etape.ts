import { Stop } from './Stop';

/**
 * Represents a step in a transportation route.
 * 
 * @property stop - The stop associated with this step.
 * @property ligne - The line associated with this step, which can be a string or null.
 */
export interface Etape {
  stop: Stop;
  ligne: string | null;
}
