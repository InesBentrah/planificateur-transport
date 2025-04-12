import React from 'react';
import { Card, CardContent } from '@/components/ui/card';
import { Separator } from '@/components/ui/separator';
import { Clock, Route, Bus } from 'lucide-react';
import { Stop } from '@/types/Stop';

interface IntineraryCardProps {
  loading: boolean;
  error: Error | null;
  arrets: Stop[];
  distanceTotale: number;
  dureeEstimee: number;
  lignesUtilisees: string[];
}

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
          <p className="text-gray-500">Chargement de l&apos;itinéraire...</p>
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
          <p className="text-gray-500">Recherchez un itinéraire pour voir les détails</p>
        </CardContent>
      </Card>
    );
  }

  return (
    <Card>
      <CardContent className="flex flex-col w-full  gap-4">
        <div className="flex justify-between items-center">
          <div className="flex items-center gap-2">
            <Clock size={18} />
            <span>{dureeEstimee > 0 ? `${dureeEstimee} min` : 'Durée inconnue'}</span>
          </div>
          <div className="flex items-center gap-2">
            <Route size={18} />
            <span>{distanceTotale.toFixed(1)} km</span>
          </div>
        </div>

        <Separator />

        {lignesUtilisees.length > 0 && (
          <div className="flex flex-col gap-2">
            <h3 className="text-sm font-medium">Lignes utilisées</h3>
            <div className="flex flex-wrap gap-2">
              {lignesUtilisees.map((ligne, index) => (
                <div 
                  key={index} 
                  className="flex items-center gap-1 bg-primary/10 text-primary rounded-full px-3 py-1"
                >
                  <Bus size={14} />
                  <span className="text-sm">{ligne}</span>
                </div>
              ))}
            </div>
          </div>
        )}

        <div className="flex flex-col gap-2">
          <h3 className="text-sm font-medium">Arrêts</h3>
          <div className="flex flex-col">
            {arrets.map((arret, index) => (
              <div key={index} className="flex items-start gap-2 py-2">
                <div className="flex flex-col items-center">
                  <div className="w-3 h-3 rounded-full bg-primary"></div>
                  {index < arrets.length - 1 && <div className="w-0.5 h-full bg-gray-300"></div>}
                </div>
                <div className="flex flex-col">
                  <span className="font-medium">{arret.lname}</span>
                  <span className="text-xs text-gray-500">
                    {arret.latitude.toFixed(5)}, {arret.longitude.toFixed(5)}
                  </span>
                </div>
              </div>
            ))}
          </div>
        </div>
      </CardContent>
    </Card>
  );
};

export default IntineraryCard;
