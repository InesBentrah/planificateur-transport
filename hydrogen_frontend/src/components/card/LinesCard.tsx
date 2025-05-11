import React, { useState } from 'react';
import { Card, CardContent } from '@/components/ui/card';
import {
  Accordion,
  AccordionContent,
  AccordionItem,
  AccordionTrigger,
} from '@/components/ui/accordion';
import { Input } from '@/components/ui/input';
import { Search } from 'lucide-react';
import { Badge } from '@/components/ui/badge';
import { LineBasicInfo, LinesGroupedByType } from '@/hooks/useLines';

import { getContrastColor } from '@/utils/colorUtils';
import { getTransportIcon } from '@/utils/getTransportIcon';

/**
 * Propriétés pour le composant `LinesCard`.
 */
interface LineCardProps {
  /** Les lignes de transport groupées par type. */
  lines: LinesGroupedByType;
  /** L'identifiant de la ligne actuellement sélectionnée, ou `null`. */
  selectedLine: string | null;
  /** Indique si les données des lignes sont en cours de chargement. */
  loading: boolean;
  /** Message d'erreur en cas de problème lors du chargement des lignes, ou `null`. */
  error: string | null;
  /**
   * Fonction de rappel appelée lorsqu'une ligne est sélectionnée.
   * @param lineId - L'identifiant de la ligne sélectionnée.
   * @param color - La couleur de la ligne sélectionnée.
   */
  onLineSelect: (lineId: string, color: string) => void;
}

/**
 * Composant `LinesCard` qui affiche une liste de lignes de transport.
 * Permet de rechercher des lignes et de les sélectionner pour afficher leurs détails.
 * Les lignes sont regroupées par type (métro, bus, etc.) dans des sections accordéon.
 *
 * @param props - Les propriétés du composant.
 * @returns Le composant carte affichant les lignes.
 */
const LinesCard: React.FC<LineCardProps> = ({
  lines,
  selectedLine,
  loading,
  error,
  onLineSelect,
}) => {
  const [searchTerm, setSearchTerm] = useState<string>('');

  /**
   * Filtre les lignes affichées en fonction du terme de recherche saisi par l'utilisateur.
   * La recherche s'effectue sur le nom de la ligne (insensible à la casse).
   */
  const filteredLines = React.useMemo(() => {
    if (!searchTerm.trim()) return lines;

    const result: LinesGroupedByType = {};

    Object.entries(lines).forEach(([type, typeLines]) => {
      if (!typeLines) return;

      const filteredTypeLines: Record<string, LineBasicInfo> = {};

      Object.entries(typeLines).forEach(([id, line]) => {
        if (line.name.toLowerCase().includes(searchTerm.toLowerCase())) {
          filteredTypeLines[id] = line;
        }
      });

      if (Object.keys(filteredTypeLines).length > 0) {
        result[type] = filteredTypeLines;
      }
    });

    return result;
  }, [lines, searchTerm]);

  return (
    <Card>
      <CardContent className="flex flex-col w-full gap-2 justify-center">
        <div className="relative">
          <Search className="absolute left-2 top-2.5 h-4 w-4 text-muted-foreground" />
          <Input
            placeholder="Rechercher une ligne..."
            className="pl-8"
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
          />
        </div>

        {loading ? (
          <div className="flex items-center justify-center w-full p-4">
            <div className="animate-spin rounded-full h-10 w-10 border-b-2 border-gray-300"></div>
          </div>
        ) : error ? (
          <span className="text-red-500">{error}</span>
        ) : (
          <Accordion type="multiple" className="w-full">
            {Object.entries(filteredLines).map(([type, typeLines]) => (
              <AccordionItem key={type} value={type}>
                <AccordionTrigger className="font-medium">
                  <div className="flex items-center">
                    {getTransportIcon(type)}
                    <span>
                      {type} (
                      {typeLines ? Object.keys(typeLines).length : 0})
                    </span>
                  </div>
                </AccordionTrigger>
                <AccordionContent>
                  <div className="grid grid-cols-2 gap-2 sm:grid-cols-3 md:grid-cols-4">
                    {typeLines &&
                      Object.entries(typeLines).map(([id, line]) => (
                        <Badge
                          key={id}
                          variant={selectedLine === id ? 'default' : 'outline'}
                          className="cursor-pointer flex items-center justify-center"
                          style={{
                            backgroundColor:
                              selectedLine === id
                                ? `#${line.color}`
                                : 'transparent',
                            color:
                              selectedLine === id
                                ? getContrastColor(line.color)
                                : 'inherit',
                            borderColor: `#${line.color}`,
                          }}
                          onClick={() => onLineSelect(id, line.color)}
                        >
                          {line.name}
                        </Badge>
                      ))}
                  </div>
                </AccordionContent>
              </AccordionItem>
            ))}
          </Accordion>
        )}
      </CardContent>
    </Card>
  );
};

export default LinesCard;
