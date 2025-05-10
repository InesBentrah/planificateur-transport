/**
 * Analyse une chaîne de caractères pour en extraire des coordonnées de latitude et longitude.
 * Accepte les formats "lat, lng", "lat; lng" ou "lat lng".
 * Valide que la latitude est entre -90 et 90, et la longitude entre -180 et 180.
 *
 * @param input - La chaîne de caractères contenant les coordonnées.
 * @returns Un objet avec les propriétés `latitude` et `longitude`, ou `null` si l'analyse échoue ou si les coordonnées sont invalides.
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
