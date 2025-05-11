import React, { useState } from 'react';
import { Card, CardContent } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { AutoComplete } from '@/components/autocomplete';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Checkbox } from '@/components/ui/checkbox';
import { Search, ArrowDownUp, Clock, MapPin, X, Ban } from 'lucide-react';
import { StopRep } from '@/types/StopRep';
import { Badge } from '@/components/ui/badge';
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
  DialogClose,
} from '@/components/ui/dialog';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import {
  Command,
  CommandEmpty,
  CommandGroup,
  CommandInput,
  CommandItem,
  CommandList,
} from '@/components/ui/command';
import { ScrollArea } from '@/components/ui/scroll-area';
import useLines from '@/hooks/useLines';
import { ToggleGroup, ToggleGroupItem } from '@/components/ui/toggle-group';
import { getTransportIcon } from '@/utils/getTransportIcon'; // Assurez-vous que le chemin est correct

/**
 * Properties for the `SearchCard` component.
 */
interface SearchCardProps {
  /** L'arrêt de départ sélectionné ou `null` s'il n'y en a pas. */
  position: StopRep | null;
  /** L'arrêt de destination sélectionné ou `null` s'il n'y en a pas. */
  destination: StopRep | null;
  /**
   * Fonction de rappel pour mettre à jour l'arrêt de départ.
   * @param value - Le nouvel arrêt de départ ou `null`.
   */
  onPositionChange: (value: StopRep | null) => void;
  /**
   * Fonction de rappel pour mettre à jour l'arrêt de destination.
   * @param value - Le nouvel arrêt de destination ou `null`.
   */
  onDestinationChange: (value: StopRep | null) => void;
  /**
   * Fonction de rappel pour lancer la recherche d'itinéraire.
   * @param departureTime - L'heure de départ optionnelle (format ISO string ou similaire).
   * @param stationsToAvoid - Liste optionnelle des noms des stations à éviter.
   * @param linesToAvoid - Liste optionnelle des noms des lignes à éviter.
   */
  onSearchItinerary: (
    departureTime?: string,
    stationsToAvoid?: string[],
    linesToAvoid?: string[],
  ) => void;
  /** Indique si la recherche d'itinéraire est en cours. Par défaut à `false`. */
  loading?: boolean;
}

/**
 * Représente une adresse (ou un lieu) retournée par une API de géocodage.
 * Utilisé typiquement pour les suggestions d'autocomplétion d'adresses.
 */
interface AddressFeature {
  /** Propriétés de l'adresse, incluant le libellé et le score de pertinence. */
  properties: {
    /** Le libellé complet de l'adresse. */
    label: string;
    /** Un score indiquant la pertinence du résultat (plus élevé est mieux). */
    score: number;
  };
  /** Informations géométriques de l'adresse. */
  geometry: {
    /** Le type de géométrie (généralement 'Point' pour une adresse). */
    type: string;
    /** Les coordonnées géographiques [longitude, latitude]. */
    coordinates: [number, number];
  };
}

/**
 * Structure de la réponse attendue d'une API de géocodage d'adresses.
 * Contient une liste de `AddressFeature`.
 */
interface AddressApiResponse {
  /** Liste des adresses ou lieux correspondants à la recherche. */
  features: AddressFeature[];
}

/**
 * Coordonnées délimitant la région Île-de-France.
 * Utilisé pour restreindre les recherches géographiques ou l'affichage sur une carte.
 * Le format est `[[latitude_min, longitude_min], [latitude_max, longitude_max]]`.
 */
const idfBounds: [[number, number], [number, number]] = [
  [48.46, 1.76], // Coin sud-ouest (latitude, longitude)
  [49.153, 3.16], // Coin nord-est (latitude, longitude)
];

/**
 * Configuration des types de transport disponibles.
 * Chaque objet contient un identifiant unique et un libellé pour l'affichage.
 */
const transportTypesConfig = [
  { id: 'Rail', label: 'RER/Train' },
  { id: 'Subway', label: 'Métro' },
  { id: 'Bus', label: 'Bus' },
  { id: 'Tram', label: 'Tramway' },
  { id: 'Funicular', label: 'Funiculaire' },
];

/**
 * Composant `SearchCard` permettant à l'utilisateur de rechercher un itinéraire.
 * Il inclut des champs pour le départ, la destination, la gestion de l'heure de départ,
 * la géolocalisation, et des options avancées pour éviter des stations ou des lignes.
 *
 * @param props - Les propriétés du composant.
 * @returns Le composant carte de recherche d'itinéraire.
 */
const SearchCard: React.FC<SearchCardProps> = ({
  position,
  destination,
  onPositionChange,
  onDestinationChange,
  onSearchItinerary,
  loading = false,
}) => {
  /** État pour l'heure de départ personnalisée (format YYYY-MM-DDTHH:mm). */
  const [departureTime, setDepartureTime] = useState<string>('');
  /** État indiquant si l'utilisateur souhaite utiliser une heure de départ personnalisée. */
  const [useCustomTime, setUseCustomTime] = useState<boolean>(false);
  /** État indiquant si la géolocalisation est en cours. */
  const [geolocLoading, setGeolocLoading] = useState<boolean>(false);
  /** État pour la liste des stations à éviter lors de la recherche d'itinéraire. */
  const [stationsToAvoid, setStationsToAvoid] = useState<StopRep[]>([]);
  /** État pour la liste des noms de lignes à éviter. */
  const [linesToAvoid, setLinesToAvoid] = useState<string[]>([]);
  /** État pour la requête de recherche de ligne à éviter. */
  const [lineSearchQuery, setLineSearchQuery] = useState<string>('');
  /** État pour les types de transport sélectionnés à éviter ou à privilégier. Type Rail par défaut */
  const [selectedTransportTypes, setSelectedTransportTypes] = useState<
    string[]
  >(['Rail']);

  /** Récupère la liste des lignes disponibles via le hook `useLines`. */
  const { lines } = useLines();

  /**
   * Inverse les valeurs actuelles de la position et de la destination.
   */
  const switchPositionAndDestination = () => {
    const temp = position;
    onPositionChange(destination);
    onDestinationChange(temp);
  };

  /**
   * Lance la recherche d'itinéraire en utilisant les paramètres actuels
   * (heure de départ, stations à éviter, lignes à éviter).
   */
  const handleSearch = () => {
    onSearchItinerary(
      useCustomTime ? departureTime : undefined,
      stationsToAvoid.map((station) => station.lname),
      linesToAvoid,
    );
  };

  /**
   * Tente d'obtenir la position actuelle de l'utilisateur via l'API de géolocalisation du navigateur.
   * Si réussie et dans les limites de l'Île-de-France, met à jour la position de départ.
   * Affiche des alertes en cas d'erreur ou si la position est hors limites.
   */
  const handleGeolocation = () => {
    if (navigator.geolocation) {
      setGeolocLoading(true);
      navigator.geolocation.getCurrentPosition(
        (pos) => {
          const { latitude, longitude } = pos.coords;

          if (
            latitude >= idfBounds[0][0] &&
            latitude <= idfBounds[1][0] &&
            longitude >= idfBounds[0][1] &&
            longitude <= idfBounds[1][1]
          ) {
            const currentLocation: StopRep = {
              lname: `Ma position (${latitude.toFixed(5)}, ${longitude.toFixed(
                5,
              )})`,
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
          console.error('Erreur de géolocalisation:', error);
          alert(
            "Impossible d'obtenir votre position. Veuillez vérifier vos paramètres de localisation.",
          );
          setGeolocLoading(false);
        },
        { enableHighAccuracy: true },
      );
    } else {
      alert(
        "La géolocalisation n'est pas prise en charge par votre navigateur.",
      );
    }
  };

  /**
   * Réinitialise la position de départ à `null`.
   */
  const clearPosition = () => {
    onPositionChange(null);
  };

  /**
   * Réinitialise la destination à `null`.
   */
  const clearDestination = () => {
    onDestinationChange(null);
  };

  /**
   * Récupère les suggestions d'arrêts et d'adresses en fonction d'une requête.
   * Interroge une API backend pour les arrêts et l'API `api-adresse.data.gouv.fr` pour les adresses.
   * Fusionne et filtre les résultats pour ne conserver que ceux en Île-de-France pour les adresses.
   * @param query - Le terme de recherche.
   * @returns Une promesse résolue avec un tableau de `StopRep` combinant arrêts et adresses.
   * @throws Une erreur si la récupération des résultats échoue.
   */
  const fetchStops = async (query: string): Promise<StopRep[]> => {
    if (!query || query.trim() === '') {
      return [];
    }

    try {
      const stopsPromise = fetch(
        `/api/stops?query=${encodeURIComponent(query)}`,
      )
        .then((response) => {
          if (!response.ok) {
            console.error(
              'Failed to fetch stops from backend:',
              response.statusText,
            );
            return [];
          }
          return response.json() as Promise<StopRep[]>;
        })
        .catch((error) => {
          console.error('Error fetching stops from backend:', error);
          return [];
        });

      const addressesPromise = fetch(
        `https://api-adresse.data.gouv.fr/search/?q=${encodeURIComponent(
          query,
        )}&limit=20`,
      )
        .then((response) => {
          if (!response.ok) {
            return { features: [] } as AddressApiResponse;
          }
          return response.json() as Promise<AddressApiResponse>;
        })
        .catch(() => ({ features: [] } as AddressApiResponse));

      const [stops, addressesData] = await Promise.all([
        stopsPromise,
        addressesPromise,
      ]);

      const stopResults: StopRep[] = stops;

      const allAddressResults: StopRep[] = addressesData.features.map(
        (feature) => ({
          lname: feature.properties.label,
          latitude: feature.geometry.coordinates[1],
          longitude: feature.geometry.coordinates[0],
        }),
      );

      const addressResults: StopRep[] = allAddressResults.filter((address) => {
        const lat = address.latitude;
        const lng = address.longitude;
        return (
          lat >= idfBounds[0][0] &&
          lat <= idfBounds[1][0] &&
          lng >= idfBounds[0][1] &&
          lng <= idfBounds[1][1]
        );
      });

      const combinedResults: StopRep[] = [...stopResults, ...addressResults];

      return combinedResults;
    } catch (error) {
      console.error('Failed to fetch search results:', error);
      throw error; // Re-throw pour que l'appelant puisse gérer
    }
  };

  /**
   * Ajoute une station à la liste des stations à éviter, si elle n'y est pas déjà.
   * @param station - L'objet `StopRep` de la station à ajouter.
   */
  const addStationToAvoid = (station: StopRep) => {
    if (!stationsToAvoid.some((s) => s.lname === station.lname)) {
      setStationsToAvoid([...stationsToAvoid, station]);
    }
  };

  /**
   * Retire une station de la liste des stations à éviter.
   * @param stationName - Le nom (`lname`) de la station à retirer.
   */
  const removeStationToAvoid = (stationName: string) => {
    setStationsToAvoid(stationsToAvoid.filter((s) => s.lname !== stationName));
  };

  /**
   * Ajoute un nom de ligne à la liste des lignes à éviter, si elle n'y est pas déjà et n'est pas vide.
   * Réinitialise ensuite le champ de recherche de ligne.
   * @param lineName - Le nom de la ligne à ajouter.
   */
  const addLineToAvoid = (lineName: string) => {
    if (!linesToAvoid.includes(lineName) && lineName.trim() !== '') {
      setLinesToAvoid([...linesToAvoid, lineName]);
    }
    setLineSearchQuery('');
  };

  /**
   * Retire une ligne de la liste des lignes à éviter.
   * @param line - Le nom de la ligne à retirer.
   */
  const removeLineToAvoid = (line: string) => {
    setLinesToAvoid(linesToAvoid.filter((l) => l !== line));
  };

  /**
   * Met à jour la liste des types de transport sélectionnés en remplaçant la sélection actuelle
   * par le type cliqué, ou en vidant la sélection si on clique sur le type déjà sélectionné
   * @param types - Un tableau des identifiants des types de transport sélectionnés.
   */
  const handleTransportTypeChange = (types: string[]) => {
    if (types.length === 0) {
      setSelectedTransportTypes([]);
      return;
    }

    const lastClickedType = types[types.length - 1];

    if (types.length === 1) {
      setSelectedTransportTypes(types);
      return;
    }

    const newType = types.find(
      (type) => !selectedTransportTypes.includes(type),
    );

    if (newType) {
      setSelectedTransportTypes([newType]);
    } else {
      setSelectedTransportTypes([lastClickedType]);
    }
  };

  /**
   * Détermine si le bouton de recherche d'itinéraire doit être désactivé.
   * La recherche est désactivée si la position ou la destination est manquante,
   * si une recherche est déjà en cours, ou si l'heure personnalisée est activée mais non renseignée.
   */
  const isSearchDisabled =
    !position || !destination || loading || (useCustomTime && !departureTime);

  /**
   * Traduit un identifiant de type de ligne en son libellé lisible par l'utilisateur.
   * Utilise la configuration `transportTypesConfig`.
   * @param typeId - L'identifiant du type de ligne (ex: 'Subway', 'Bus').
   * @returns Le libellé correspondant (ex: 'Métro', 'Bus'), ou l'identifiant si non trouvé.
   */
  const translateLineType = (typeId: string): string => {
    const foundType = transportTypesConfig.find((t) => t.id === typeId);
    return foundType ? foundType.label : typeId;
  };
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
              <MapPin
                size={18}
                className={geolocLoading ? 'animate-pulse' : ''}
              />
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

        {/* Section pour éviter des lignes/stations */}
        <div className="flex items-center justify-between mb-2">
          <div className="text-sm font-medium">
            Préférences d&apos;itinéraire
          </div>
          <Dialog>
            <DialogTrigger asChild>
              <Button
                variant="outline"
                size="sm"
                className="flex items-center gap-1"
              >
                <Ban size={16} />
                <span>Éviter</span>
                {(stationsToAvoid.length > 0 || linesToAvoid.length > 0) && (
                  <Badge variant="secondary" className="ml-1">
                    {stationsToAvoid.length + linesToAvoid.length}
                  </Badge>
                )}
              </Button>
            </DialogTrigger>
            <DialogContent className="sm:max-w-[425px]">
              <DialogHeader>
                <DialogTitle>Éviter des lignes ou des stations</DialogTitle>
              </DialogHeader>
              <Tabs defaultValue="stations" className="w-full">
                <TabsList className="grid w-full grid-cols-2">
                  <TabsTrigger value="stations">Stations</TabsTrigger>
                  <TabsTrigger value="lines">Lignes</TabsTrigger>
                </TabsList>
                <TabsContent value="stations" className="space-y-4">
                  <div className="space-y-2">
                    <Label htmlFor="stationToAvoid">Stations à éviter</Label>
                    <AutoComplete
                      fetchOptions={fetchStops}
                      emptyMessage="Aucun résultat."
                      placeholder="Rechercher une station"
                      onValueChange={(value) =>
                        value && addStationToAvoid(value)
                      }
                      value={null}
                    />
                    <div className="flex flex-wrap gap-2 mt-2">
                      {stationsToAvoid.map((station) => (
                        <Badge
                          key={station.lname}
                          variant="secondary"
                          className="flex items-center gap-1"
                        >
                          {station.lname}
                          <Button
                            variant="ghost"
                            size="icon"
                            className="h-4 w-4 p-0 ml-1"
                            onClick={() => removeStationToAvoid(station.lname)}
                          >
                            <X size={10} />
                          </Button>
                        </Badge>
                      ))}
                      {stationsToAvoid.length === 0 && (
                        <div className="text-sm text-muted-foreground">
                          Aucune station à éviter sélectionnée
                        </div>
                      )}
                    </div>
                  </div>
                </TabsContent>
                <TabsContent value="lines" className="space-y-4">
                  <div className="space-y-2">
                    <Label>Types de transport</Label>
                    <ToggleGroup
                      type="multiple"
                      variant="outline"
                      value={selectedTransportTypes}
                      onValueChange={handleTransportTypeChange}
                      className="w-full"
                    >
                      {transportTypesConfig.map((type) => (
                        <ToggleGroupItem
                          key={type.id}
                          value={type.id}
                          aria-label={type.label}
                          className="flex items-center hover:bg-transparent hover:cursor-pointer"
                        >
                          {getTransportIcon(type.id)}
                        </ToggleGroupItem>
                      ))}
                    </ToggleGroup>
                  </div>
                  <div className="space-y-2">
                    <Label htmlFor="lineToAvoid">Lignes à éviter</Label>
                    <Command className="rounded-lg border shadow-md">
                      <CommandInput
                        placeholder="Rechercher une ligne..."
                        value={lineSearchQuery}
                        onValueChange={setLineSearchQuery}
                      />
                      <CommandList>
                        <CommandEmpty>
                          Aucune ligne trouvée pour les types sélectionnés.
                        </CommandEmpty>
                        <ScrollArea className="h-[150px]">
                          {Object.entries(lines)
                            .filter(([typeId]) =>
                              selectedTransportTypes.includes(typeId),
                            )
                            .map(([typeId, linesOfType]) => {
                              if (!linesOfType) return null;

                              const matchingLines = Object.entries(
                                linesOfType,
                              ).filter(([, lineInfo]) =>
                                lineInfo.name
                                  .toLowerCase()
                                  .includes(lineSearchQuery.toLowerCase()),
                              );

                              if (matchingLines.length === 0) return null;

                              return (
                                <CommandGroup
                                  key={typeId}
                                  heading={translateLineType(typeId)}
                                >
                                  {matchingLines.map(([id, lineInfo]) => (
                                    <CommandItem
                                      key={id}
                                      onSelect={() =>
                                        addLineToAvoid(lineInfo.name)
                                      }
                                      className="flex items-center gap-2"
                                    >
                                      <div
                                        className="w-3 h-3 rounded-full"
                                        style={{
                                          backgroundColor: `#${lineInfo.color}`,
                                        }}
                                      />
                                      <span>{lineInfo.name}</span>
                                      <span className="text-sm text-muted-foreground ml-auto">
                                        {id}
                                      </span>
                                    </CommandItem>
                                  ))}
                                </CommandGroup>
                              );
                            })}
                        </ScrollArea>
                      </CommandList>
                    </Command>
                    <div className="flex flex-wrap gap-2 mt-2">
                      {linesToAvoid.map((line) => (
                        <Badge
                          key={line}
                          variant="secondary"
                          className="flex items-center gap-1"
                        >
                          {line}
                          <Button
                            variant="ghost"
                            size="icon"
                            className="h-4 w-4 p-0 ml-1"
                            onClick={() => removeLineToAvoid(line)}
                          >
                            <X size={10} />
                          </Button>
                        </Badge>
                      ))}
                      {linesToAvoid.length === 0 && (
                        <div className="text-sm text-muted-foreground">
                          Aucune ligne à éviter sélectionnée
                        </div>
                      )}
                    </div>
                  </div>
                </TabsContent>
              </Tabs>
              <div className="flex justify-end">
                <DialogClose asChild>
                  <Button>Fermer</Button>
                </DialogClose>
              </div>
            </DialogContent>
          </Dialog>
        </div>

        <Button
          className="w-full hover:cursor-pointer"
          size="lg"
          onClick={handleSearch}
          disabled={isSearchDisabled}
        >
          {loading ? 'Recherche en cours...' : "Trouver l'itinéraire"}
          <Search className="ml-2" />
        </Button>
      </CardContent>
    </Card>
  );
};

export default SearchCard;
