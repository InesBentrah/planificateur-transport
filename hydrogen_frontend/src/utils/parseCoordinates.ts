/**
 * Analyse une chaîne de caractères contenant des coordonnées géographiques
 * et retourne un objet contenant la latitude et la longitude, ou `null` si
 * l'entrée est invalide.
 *
 * @param input - Une chaîne de caractères représentant les coordonnées
 * géographiques. Les formats acceptés sont :
 * - "latitude, longitude"
 * - "latitude; longitude"
 * - "latitude longitude"
 *
 * @returns Un objet contenant les propriétés `latitude` et `longitude` si
 * l'entrée est valide, ou `null` si l'entrée est invalide. Les valeurs de
 * latitude doivent être comprises entre -90 et 90, et celles de longitude
 * entre -180 et 180.
 */
export default function parseCoordinates(
  input: string,
): { latitude: number; longitude: number } | null {
  // Accepte "lat, lng" ou "lat; lng" ou "lat lng"
  const match = input
    .trim()
    .match(/^(-?\d{1,3}(?:\.\d+)?)[,; ]\s*(-?\d{1,3}(?:\.\d+)?)$/);
  if (!match) return null;
  const latitude = parseFloat(match[1]);
  const longitude = parseFloat(match[2]);
  if (
    isNaN(latitude) ||
    isNaN(longitude) ||
    latitude < -90 ||
    latitude > 90 ||
    longitude < -180 ||
    longitude > 180
  ) {
    return null;
  }
  return { latitude, longitude };
}
