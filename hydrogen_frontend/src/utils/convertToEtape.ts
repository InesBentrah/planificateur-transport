import { StopRep } from '../types/StopRep';
import { Stop } from '../types/Stop';
import { convertToStop } from './convertToStop';
import { Etape } from '../types/Etape';

/**
 * Convertit un objet StopRep en un objet Etape,
 * en y ajoutant potentiellement des informations de ligne et de couleur.
 *
 * @param {StopRep} stopRep - L'objet StopRep à convertir.
 * @param {string | null} [ligne=null] - Le nom de la ligne de transport (optionnel).
 * @param {string | null} [color=null] - La couleur associée à la ligne/étape (optionnel).
 * @returns {Etape} L'objet Etape résultant.
 */
export function convertToEtape(
  stopRep: StopRep,
  ligne: string | null = null,
  color: string | null = null,
  time: string | null = null,
): Etape {
  const arret: Stop = convertToStop(stopRep);

  const etape: Etape = {
    stop: arret,
    ligne: ligne,
    color: color,
    time: time,
    nextscheduletime: null,
  };

  return etape;
}