import React from 'react';
import { Card, CardContent } from '@/components/ui/card';
import { Separator } from '@/components/ui/separator';
import { Clock, Route, Bus, Timer, ClockFading } from 'lucide-react';
import { Etape } from '@/types/Etape';
import ItineraryAccordion from '@/components/ItineraryAccordion';
import { LineColor } from '@/types/LineColor';

/**
 * Interface pour les propriétés du composant IntineraryCard.
 * @property loading - Indique si les données de l'itinéraire sont en cours de chargement.
 * @property error - Contient une erreur si le chargement a échoué, sinon null.
 * @property arrets - Tableau des étapes de l'itinéraire.
 * @property distanceTotale - Distance totale de l'itinéraire en kilomètres.
 * @property dureeEstimee - Durée estimée de l'itinéraire en minutes.
 * @property lignesUtilisees - Tableau des lignes de transport utilisées pour l'itinéraire.
 */
interface IntineraryCardProps {
  loading: boolean;
  error: Error | null;
  arrets: Etape[];
  distanceTotale: number;
  dureeEstimee: number;
  lignesUtilisees: LineColor[];
}

/**
 * Composant `IntineraryCard` pour afficher les détails d'un itinéraire.
 *
 * @param props - Les propriétés du composant IntineraryCard.
 * @returns Le composant JSX affichant la carte de l'itinéraire.
 */
const IntineraryCard: React.FC<IntineraryCardProps> = ({
  loading,
  error,
  arrets,
  distanceTotale,
  dureeEstimee,
  lignesUtilisees,
}) => {
  if (loading) {
    return (
      <Card>
        <CardContent className="flex w-full min-h-10 justify-center items-center animate-pulse">
          <div className="flex items-center justify-center w-full p-4">
            <div className="animate-spin rounded-full h-10 w-10 border-b-2 border-gray-300"></div>
          </div>
        </CardContent>
      </Card>
    );
  }

  if (error) {
    return (
      <Card>
        <CardContent className="flex w-full min-h-10 justify-center items-center">
          <p className="text-red-500">Erreur: {error.message}</p>
        </CardContent>
      </Card>
    );
  }

  if (arrets.length === 0) {
    return (
      <Card>
        <CardContent className="flex w-full min-h-10 justify-center items-center">
          <p className="text-gray-500">
            Recherchez un itinéraire pour voir les détails
          </p>
        </CardContent>
      </Card>
    );
  }

  // Trouver les heures de départ et d'arrivée
  const departureTime = arrets[0]?.time ?? 'N/A';
  const arrivalTime = arrets[arrets.length - 1]?.time ?? 'N/A';

  return (
    <Card>
      <CardContent className="flex flex-col w-full gap-4">
        <div className="flex justify-between items-center">
          <div className="flex items-center gap-2">
            <Timer size={18} />
            <span>
              {dureeEstimee > 0 ? `${dureeEstimee} min` : 'Durée inconnue'}
            </span>
          </div>
          <div className="flex items-center gap-2">
            <Route size={18} />
            <span>{distanceTotale.toFixed(1)} km</span>
          </div>
        </div>

        <div className="flex justify-between items-center">
          <div className="flex items-center gap-2">
            <Clock size={18} />
            <span>Départ: {departureTime}</span>
          </div>
          <div className="flex items-center gap-2">
            <ClockFading size={18} />
            <span>Arrivée: {arrivalTime}</span>
          </div>
        </div>

        <Separator />

        {lignesUtilisees.length > 0 && (
          <div className="flex flex-col gap-2">
            <h3 className="text-sm font-medium">Lignes utilisées</h3>
            <div className="flex flex-wrap gap-2">
              {lignesUtilisees.map((ligne, index) => (
                <React.Fragment key={index}>
                  {ligne.ligne !== 'Marche à pied' &&
                    ligne.ligne !== 'Départ' &&
                    ligne.ligne !== 'Arrivée' && (
                      <div
                        className="flex items-center gap-1 text-primary rounded-full px-3 py-1"
                        style={{
                          backgroundColor: ligne.color
                            ? `#${ligne.color}20`
                            : 'rgba(0, 0, 0, 0.1)',
                          color: ligne.color ? `#${ligne.color}` : 'inherit',
                        }}
                      >
                        <Bus size={14} />
                        <span className="text-sm ">{ligne.ligne}</span>
                      </div>
                    )}
                </React.Fragment>
              ))}
            </div>
          </div>
        )}

        <div className="flex flex-col gap-2">
          <h3 className="text-sm font-medium">Trajet</h3>
          <ItineraryAccordion arrets={arrets} />
        </div>
      </CardContent>
    </Card>
  );
};

export default IntineraryCard;
