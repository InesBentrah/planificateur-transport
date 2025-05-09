import React, { useState } from 'react';
import { Card, CardContent } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { AutoComplete } from '@/components/autocomplete';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Checkbox } from '@/components/ui/checkbox';
import { Search, ArrowDownUp, Clock, MapPin, X } from 'lucide-react';
import { StopRep } from '@/types/StopRep';

interface SearchCardProps {
  position: StopRep | null;
  destination: StopRep | null;
  onPositionChange: (value: StopRep | null) => void;
  onDestinationChange: (value: StopRep | null) => void;
  onSearchItinerary: (departureTime?: string) => void;
  loading?: boolean;
}

interface AddressFeature {
  properties: {
    label: string;
    score: number;
  };
  geometry: {
    type: string;
    coordinates: [number, number];
  };
}

interface AddressApiResponse {
  features: AddressFeature[];
}

const idfBounds: [[number, number], [number, number]] = [
  [48.46, 1.76], // Coin sud-ouest (lat, lng)
  [49.153, 3.16], // Coin nord-est (lat, lng)
];

const SearchCard: React.FC<SearchCardProps> = ({
  position,
  destination,
  onPositionChange,
  onDestinationChange,
  onSearchItinerary,
  loading = false,
}) => {
  const [departureTime, setDepartureTime] = useState<string>('');
  const [useCustomTime, setUseCustomTime] = useState<boolean>(false);
  const [geolocLoading, setGeolocLoading] = useState<boolean>(false);

  const switchPositionAndDestination = () => {
    const temp = position;
    onPositionChange(destination);
    onDestinationChange(temp);
  };

  const handleSearch = () => {
    onSearchItinerary(useCustomTime ? departureTime : undefined);
  };

  const handleGeolocation = () => {
    if (navigator.geolocation) {
      setGeolocLoading(true);
      navigator.geolocation.getCurrentPosition(
        (position) => {
          const { latitude, longitude } = position.coords;

          // Vérifier si les coordonnées sont dans les limites de l'IDF
          if (
            latitude >= idfBounds[0][0] &&
            latitude <= idfBounds[1][0] &&
            longitude >= idfBounds[0][1] &&
            longitude <= idfBounds[1][1]
          ) {
            // Créer un objet StopRep avec les coordonnées actuelles
            const currentLocation: StopRep = {
              lname: `Ma position (${latitude.toFixed(5)}, ${longitude.toFixed(5)})`,
              latitude,
              longitude,
            };
            onPositionChange(currentLocation);
          } else {
            alert("Votre position est en dehors de l'Île-de-France.");
          }
          setGeolocLoading(false);
        },
        (error) => {
          console.error("Erreur de géolocalisation:", error);
          alert("Impossible d'obtenir votre position. Veuillez vérifier vos paramètres de localisation.");
          setGeolocLoading(false);
        },
        { enableHighAccuracy: true }
      );
    } else {
      alert("La géolocalisation n'est pas prise en charge par votre navigateur.");
    }
  };

  const clearPosition = () => {
    onPositionChange(null);
  };

  const clearDestination = () => {
    onDestinationChange(null);
  };

  const fetchStops = async (query: string): Promise<StopRep[]> => {
    if (!query || query.trim() === '') {
      return [];
    }

    try {
      const stopsPromise = fetch(`/api/stops?query=${encodeURIComponent(query)}`)
        .then((response) => {
          if (!response.ok) {
            console.error(
              "Failed to fetch stops from backend:",
              response.statusText
            );
            return [];
          }
          return response.json() as Promise<StopRep[]>;
        })
        .catch((error) => {
          console.error("Error fetching stops from backend:", error);
          return [];
        });

      // Appel direct à l'API adresse
      const addressesPromise = fetch(
        `https://api-adresse.data.gouv.fr/search/?q=${encodeURIComponent(
          query
        )}&limit=20`
      )
        .then((response) => {
          if (!response.ok) {
            return { features: [] } as AddressApiResponse;
          }
          return response.json() as Promise<AddressApiResponse>;
        })
        .catch(() => ({ features: [] } as AddressApiResponse));

      // Attendre que les deux appels API se terminent
      const [stops, addressesData] = await Promise.all([
        stopsPromise,
        addressesPromise,
      ]);

      const stopResults: StopRep[] = stops;

      // Mapper les résultats des adresses au format StopRep
      const allAddressResults: StopRep[] = addressesData.features.map(
        (feature) => ({
          lname: feature.properties.label,
          latitude: feature.geometry.coordinates[1], // latitude est le deuxième élément
          longitude: feature.geometry.coordinates[0], // longitude est le premier élément
        })
      );

      // Filtrer les adresses pour ne garder que celles en Île-de-France
      const addressResults: StopRep[] = allAddressResults.filter((address) => {
        const lat = address.latitude;
        const lng = address.longitude;
        // Vérifier si les coordonnées sont dans les limites de l'IDF
        return (
          lat >= idfBounds[0][0] &&
          lat <= idfBounds[1][0] &&
          lng >= idfBounds[0][1] &&
          lng <= idfBounds[1][1]
        );
      });

      // Fusionner les deux listes de résultats
      const combinedResults: StopRep[] = [...stopResults, ...addressResults];

      return combinedResults;
    } catch (error) {
      console.error("Failed to fetch search results:", error);
      throw error;
    }
  };

  const isSearchDisabled =
    !position || !destination || loading || (useCustomTime && !departureTime);

  return (
    <Card className="flex w-full justify-center items-center">
      <CardContent className="flex flex-col w-full gap-2">
        <div className="flex items-center gap-1 w-full">
          <div className="flex flex-col items-center gap-4 w-full p-2">
            <div className="flex w-full items-center gap-2">
              <div className="relative flex-grow">
                <AutoComplete
                  fetchOptions={fetchStops}
                  emptyMessage="Aucun résultats."
                  placeholder="Votre position"
                  onValueChange={onPositionChange}
                  value={position}
                  inputClassName="pr-5"
                />
                {position && (
                  <Button
                    variant="ghost"
                    size="icon"
                    className="absolute right-0 top-1/2 -translate-y-1/2 h-7 w-7 p-0 hover:bg-accent/50"
                    onClick={clearPosition}
                    title="Effacer la position"
                  >
                    <X size={14} />
                  </Button>
                )}
              </div>
            </div>
            <div className="relative w-full">
              <AutoComplete
                fetchOptions={fetchStops}
                emptyMessage="Aucun résultats."
                placeholder="Votre destination"
                onValueChange={onDestinationChange}
                value={destination}
                inputClassName="pr-8"
              />
              {destination && (
                <Button
                  variant="ghost"
                  size="icon"
                  className="absolute right-0 top-1/2 -translate-y-1/2 h-7 w-7 p-0 hover:bg-accent/50"
                  onClick={clearDestination}
                  title="Effacer la destination"
                >
                  <X size={14} />
                </Button>
              )}
            </div>
          </div>
          <div className="flex flex-col gap-2">
            <Button
              variant="ghost"
              size="icon"
              onClick={handleGeolocation}
              disabled={geolocLoading}
              title="Utiliser ma position actuelle"
            >
              <MapPin size={18} className={geolocLoading ? "animate-pulse" : ""} />
            </Button>
            <Button
              variant="ghost"
              className="cursor-pointer"
              size="icon"
              onClick={switchPositionAndDestination}
              disabled={!position && !destination}
              title="Inverser position et destination"
            >
              <ArrowDownUp />
            </Button>
          </div>
        </div>

        <div className="flex justify-between min-h-12 mb-2">
          <div className="flex items-center space-x-2">
            <Checkbox
              id="useCustomTime"
              checked={useCustomTime}
              onCheckedChange={(checked) => setUseCustomTime(checked === true)}
            />
            <Label htmlFor="useCustomTime" className="text-sm font-medium">
              Planifier pour une heure spécifique
            </Label>
          </div>

          {useCustomTime && (
            <div className="flex items-center gap-2">
              <Clock size={20} />
              <Input
                type="time"
                value={departureTime}
                onChange={(e) => setDepartureTime(e.target.value)}
                placeholder="HH:mm"
                className="w-full"
              />
            </div>
          )}
        </div>

        <Button
          className="w-full hover:cursor-pointer"
          size="lg"
          onClick={handleSearch}
          disabled={isSearchDisabled}
        >
          {loading ? "Recherche en cours..." : "Trouver l'itinéraire"}
          <Search className="ml-2" />
        </Button>
      </CardContent>
    </Card>
  );
};

export default SearchCard;
