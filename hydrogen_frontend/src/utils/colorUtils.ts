/**
 * Détermine la couleur de texte (noir ou blanc) offrant le meilleur contraste.
 *
 * @param hexColor - La couleur de fond au format hexadécimal (sans le '#', ex: "RRGGBB").
 * @returns La couleur de texte contrastée ("#000000" pour noir ou "#ffffff" pour blanc).
 */
export const getContrastColor = (hexColor: string): string => {
  // Convertir la couleur hex en RGB
  const r = parseInt(hexColor.substring(0, 2), 16);
  const g = parseInt(hexColor.substring(2, 4), 16);
  const b = parseInt(hexColor.substring(4, 6), 16);

  // Calculer la luminosité (formule standard)
  const luminance = (0.299 * r + 0.587 * g + 0.114 * b) / 255;

  // Retourner blanc ou noir selon la luminosité
  return luminance > 0.5 ? '#000000' : '#ffffff';
};
