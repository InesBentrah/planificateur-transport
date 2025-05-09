// Fonction pour déterminer la couleur du texte en fonction de la couleur de fond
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
