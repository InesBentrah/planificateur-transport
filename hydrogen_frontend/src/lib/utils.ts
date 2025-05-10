import { clsx, type ClassValue } from "clsx"
import { twMerge } from "tailwind-merge"

/**
 * Fusionne des classes CSS avec `clsx` et `tailwind-merge`.
 * @param inputs - Valeurs de classes à fusionner.
 * @returns Chaîne de classes CSS optimisée.
 */
export function cn(...inputs: ClassValue[]) {
  return twMerge(clsx(inputs))
}
