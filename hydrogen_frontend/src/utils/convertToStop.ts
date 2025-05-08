import { Stop } from '../types/Stop';
import { StopRep } from '../types/StopRep';

/**
 * Convertit un objet StopRep en un objet Stop.
 *
 * @param {StopRep} stopRep - L'objet StopRep à convertir.
 * @returns {Stop} L'objet Stop résultant.
 */
export function convertToStop(stopRep: StopRep): Stop {
  const stop: Stop = {
    nomArret: stopRep.lname,
    coordonnees: {
      latitude: stopRep.latitude,
      longitude: stopRep.longitude,
    },
  };
  return stop;
}