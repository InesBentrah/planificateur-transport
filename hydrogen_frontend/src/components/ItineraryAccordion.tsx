import React, { useMemo } from 'react';
import { Etape } from '@/types/Etape';
import {
  Accordion,
  AccordionContent,
  AccordionItem,
  AccordionTrigger,
} from '@/components/ui/accordion';
import { Bus, ChevronRight, Circle, Footprints, Clock } from 'lucide-react';

interface ItineraryAccordionProps {
  arrets: Etape[];
}

interface GroupedEtape {
  type: 'single' | 'group';
  ligne: string | null;
  etapes: Etape[];
}

function shiftEtapes(etapes: Etape[]): Etape[] {
  return etapes.map((etape, idx, arr) => {
    if (idx === arr.length - 1) return { ...etape, ligne: null, color: null }; // dernier arrêt
    const next = arr[idx + 1];
    return { ...etape, ligne: next.ligne, color: next.color };
  });
}

const ItineraryAccordion: React.FC<ItineraryAccordionProps> = ({ arrets }) => {
  // Group consecutive stops by line
  const groupedArrets = useMemo(() => {
    const shiftedArrets = shiftEtapes(arrets);
    const result: GroupedEtape[] = [];
    let currentGroup: Etape[] = [];
    let currentLigne: string | null = null;

    shiftedArrets.forEach((arret, index) => {
      // Start a new group if this is the first stop or the line changes
      if (index === 0 || arret.ligne !== currentLigne) {
        // Save the previous group if it exists
        if (currentGroup.length > 0) {
          result.push({
            type: currentGroup.length > 1 ? 'group' : 'single',
            ligne: currentLigne,
            etapes: [...currentGroup],
          });
        }
        
        // Start a new group
        currentGroup = [arret];
        currentLigne = arret.ligne;
      } else {
        // Add to the current group
        currentGroup.push(arret);
      }
    });

    // Add the last group
    if (currentGroup.length > 0) {
      result.push({
        type: currentGroup.length > 1 ? 'group' : 'single',
        ligne: currentLigne,
        etapes: [...currentGroup],
      });
    }

    return result;
  }, [arrets]);

  if (arrets.length === 0) {
    return <div className="text-gray-500">Aucun arrêt à afficher</div>;
  }

  // Helper function to render the appropriate icon based on line type
  const renderLineIcon = (ligne: string | null, size: number = 12) => {
    if (ligne === "Départ" || ligne === "Arrivée") {
      return null
    }
    if (ligne === "Marche à pied") {
      return <Footprints size={size} />;
    }
    return <Bus size={size} />;
  };

  // Helper function to render time information
  const renderTimeInfo = (arret: Etape) => {
    if (!arret.time && !arret.nextscheduletime) return null;
    
    return (
      <div className="flex flex-col text-xs text-gray-500 mt-1">
        {arret.time && (
          <div className="flex items-center gap-1">
            <Clock size={12} />
            <span>Arrivée: {arret.time}</span>
          </div>
        )}
        {arret.nextscheduletime && (
          <div className="flex items-center gap-1">
            <Clock size={12} />
            <span>Prochain passage: {arret.nextscheduletime}</span>
          </div>
        )}
      </div>
    );
  };

  return (
    <div className="flex flex-col relative">
      {/* Vertical dashed line that runs through the entire itinerary */}
      <div className="absolute left-[6px] top-3 bottom-3 w-0.5 bg-gray-300"></div>
      
      {groupedArrets.map((group, groupIndex) => {
        const isLast = groupIndex === groupedArrets.length - 1;
        
        if (group.type === 'single') {
          // Single stop
          const arret = group.etapes[0];
          return (
            <div key={`single-${groupIndex}`} className={`flex ${isLast ? 'items-end' : 'items-start' } gap-2 py-2 relative z-10 `}>
              <div className="flex flex-col items-center">
                <div 
                  className="w-3 h-3 rounded-full"
                  style={{backgroundColor: arret.color ? `#${arret.color}` : '#000'}}
                ></div>
              </div>
              <div className="flex flex-col">
                <span className="font-medium">{arret?.stop?.nomArret}</span>
                {arret.ligne && (
                  <span className="text-xs text-gray-500">
                    <div className="flex items-center gap-1">
                      {renderLineIcon(arret.ligne, 12)}
                      <span>{arret.ligne}</span>
                    </div>
                  </span>
                )}
                {renderTimeInfo(arret)}
              </div>
            </div>
          );
        } else {
          // Group of stops on the same line
          const firstStop = group.etapes[0];
          const lastStop = group.etapes[group.etapes.length - 1];
          const stopsCount = group.etapes.length;
          
          // Special case for exactly 2 stops
          if (stopsCount === 2) {
            return (
              <React.Fragment key={`group-${groupIndex}`}>
                {/* First stop */}
                <div className="flex items-start gap-2 py-2 relative z-10">
                  <div className="flex flex-col items-center">
                    <div 
                    className="w-3 h-3 rounded-full"
                    style={{backgroundColor: firstStop.color ? `#${firstStop.color}` : '#000'}}
                    ></div>
                  </div>
                  <div className="flex flex-col">
                    <span className="font-medium">{firstStop.stop.nomArret}</span>
                    <div className="flex items-center gap-1 text-xs text-gray-500">
                      {renderLineIcon(group.ligne, 12)}
                      <span>{group.ligne}</span>
                    </div>
                    {renderTimeInfo(firstStop)}
                  </div>
                </div>
                
                {/* Last stop */}
                <div className="flex items-start gap-2 py-2 relative z-10">
                  <div className="flex flex-col items-center">
                    <div 
                      className="w-3 h-3 rounded-full"
                      style={{backgroundColor: lastStop.color ? `#${lastStop.color}` : '#0FF'}}
                    ></div>
                  </div>
                  <div className="flex flex-col">
                    <span className="font-medium">{lastStop.stop.nomArret}</span>
                  </div>
                </div>
              </React.Fragment>
            );
          }
          
          return (
            <Accordion
              key={`group-${groupIndex}`}
              type="single"
              collapsible
              className="w-full"
            >
              <AccordionItem value={`item-${groupIndex}`} className="border-0">
                <div className="flex items-start gap-2 relative z-10">
                  <div className="flex flex-col items-center">
                    <div 
                    className="w-3 h-3 rounded-full"
                    style={{backgroundColor: firstStop.color ? `#${firstStop.color}` : '#000'}}
                  ></div>
                  </div>
                  <div className="flex-1">
                    <AccordionTrigger className="py-2 hover:no-underline">
                      <div className="flex flex-col items-start text-left">
                        <span className="font-medium">
                          {firstStop.stop.nomArret}
                        </span>
                        <div className="flex items-center gap-2">
                          <div className="flex items-center gap-1 bg-primary/10 text-primary rounded-full px-3 py-1">
                            {renderLineIcon(group.ligne, 14)}
                            <span className="text-sm">{group.ligne}</span>
                          </div>
                          <span className="text-sm text-gray-500">
                            {stopsCount} arrêts
                          </span>
                        </div>
                        <div className="flex items-center gap-1 mt-1">
                          <span className="font-medium">{firstStop.stop.nomArret}</span>
                          <ChevronRight size={14} className="text-gray-400" />
                          <span className="font-medium">{lastStop.stop.nomArret}</span>
                        </div>
                        {firstStop.time && (
                          <div className="flex items-center gap-1 text-xs text-gray-500 mt-1">
                            <Clock size={12} />
                            <span>Départ: {firstStop.time}</span>
                            {lastStop.time && (
                              <>
                                <span className="mx-1">→</span>
                                <span>Arrivée: {lastStop.time}</span>
                              </>
                            )}
                          </div>
                        )}
                      </div>
                    </AccordionTrigger>
                    
                    <AccordionContent>
                      <div className="ml-2 border-l-2 border-dashed border-gray-300 pl-4 py-2">
                        {group.etapes.map((arret, index) => (
                          <div key={index} className="flex flex-col py-1">
                            <div className="flex items-center gap-2">
                              {index > 0 && index < group.etapes.length - 1 ? (
                                <Circle size={8} className="text-gray-400" />
                              ) : (
                                <div className="w-2 h-2 rounded-full bg-primary"></div>
                              )}
                              <span className={index === 0 || index === group.etapes.length - 1 ? "font-medium" : ""}>
                                {arret?.stop?.nomArret}
                              </span>
                            </div>
                          </div>
                        ))}
                      </div>
                    </AccordionContent>
                  </div>
                </div>
              </AccordionItem>
              
              {/* Last stop of the group */}
              <div className="flex items-end gap-2 relative z-10">
                <div className="flex flex-col items-center">
                  <div 
                    className="w-3 h-3 rounded-full"
                    style={{backgroundColor: lastStop.color ? `#${lastStop.color}` : '#000'}}
                  ></div>
                </div>
                <div className="flex-1">
                  <div className="py-2">
                    <span className="font-medium">{lastStop.stop.nomArret}</span>
                    {renderTimeInfo(lastStop)}
                  </div>
                </div>
              </div>
            </Accordion>
          );
        }
      })}
    </div>
  );
};

export default ItineraryAccordion;
