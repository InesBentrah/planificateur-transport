import React, { useMemo } from 'react';
import {
  Accordion,
  AccordionContent,
  AccordionItem,
  AccordionTrigger,
} from '@/components/ui/accordion';
import {
  Bus,
  ChevronRight,
  Circle,
  Footprints,
  Clock,
  MapPin,
} from 'lucide-react';
import { Stop } from '@/types/Stop';
import { Etape } from '@/types/Etape';

interface Segment {
  type: 'transport' | 'walking' | 'departure' | 'arrival';
  ligne: string | null;
  color: string | null;
  stops: {
    stop: Stop;
    time: string | null;
    nextscheduletime: string | null;
  }[];
  departureTime: string | null;
  arrivalTime: string | null;
}

interface ItineraryAccordionProps {
  arrets: Etape[];
}

const ItineraryAccordion: React.FC<ItineraryAccordionProps> = ({ arrets }) => {
  // Convertir les étapes en segments
  const segments = useMemo(() => {
    const result: Segment[] = [];

    // Cas particulier : aucun arrêt
    if (arrets.length === 0) {
      return result;
    }

    // Cas particulier : un seul arrêt
    if (arrets.length === 1) {
      result.push({
        type: 'departure',
        ligne: arrets[0].ligne,
        color: arrets[0].color,
        stops: [
          {
            stop: arrets[0].stop,
            time: arrets[0].time,
            nextscheduletime: arrets[0].nextscheduletime,
          },
        ],
        departureTime: arrets[0].time,
        arrivalTime: null,
      });
      return result;
    }

    // Traiter les segments
    let currentSegment: Segment | null = null;

    for (let i = 0; i < arrets.length; i++) {
      const currentArret = arrets[i];

      // Premier arrêt
      if (i === 0) {
        currentSegment = {
          type: 'departure',
          ligne: currentArret.ligne,
          color: currentArret.color,
          stops: [
            {
              stop: currentArret.stop,
              time: currentArret.time,
              nextscheduletime: currentArret.nextscheduletime,
            },
          ],
          departureTime: currentArret.time,
          arrivalTime: null,
        };
        result.push(currentSegment);
        continue;
      }

      const prevArret = arrets[i - 1];

      if (currentArret.ligne === 'Arrivée') {
        if (
          result[result.length - 1] &&
          result[result.length - 1].type === 'walking'
        ) {
          // Si le dernier segment est une marche à pied, on l'affiche ici
          result[result.length - 1].stops.push({
            stop: currentArret.stop,
            time: currentArret.time,
            nextscheduletime: currentArret.nextscheduletime,
          });
        }

        currentSegment = {
          type: 'arrival',
          ligne: null,
          color: currentArret.color,
          stops: [
            {
              stop: currentArret.stop,
              time: currentArret.time,
              nextscheduletime: currentArret.nextscheduletime,
            },
          ],
          departureTime: null,
          arrivalTime: currentArret.time,
        };
        result.push(currentSegment);
        break;
      }

      // Si la ligne change, créer un nouveau segment
      if (prevArret && prevArret.ligne !== currentArret.ligne) {
        // Créer un nouveau segment
        currentSegment = {
          type:
            currentArret.ligne === 'Marche à pied' ? 'walking' : 'transport',
          ligne: currentArret.ligne,
          color: currentArret.color,
          stops: [
            {
              stop: prevArret.stop,
              time: prevArret.time,
              nextscheduletime: prevArret.nextscheduletime,
            },
            {
              stop: currentArret.stop,
              time: currentArret.time,
              nextscheduletime: currentArret.nextscheduletime,
            },
          ],
          departureTime: prevArret.time,
          arrivalTime: currentArret.time,
        };
        result.push(currentSegment);
      } else if (
        currentSegment &&
        currentSegment.type !== 'departure' &&
        currentSegment.type !== 'arrival'
      ) {
        // Ajouter l'arrêt au segment courant
        currentSegment.stops.push({
          stop: currentArret.stop,
          time: currentArret.time,
          nextscheduletime: currentArret.nextscheduletime,
        });

        // Mettre à jour l'heure d'arrivée du segment
        currentSegment.arrivalTime = currentArret.time;
      }
    }

    // Après avoir traité tous les segments
    if (result.length > 0 && arrets.length > 0) {
      const lastArret = arrets[arrets.length - 1];
      const lastSegment = result[result.length - 1];

      // Si le dernier segment est une marche à pied avec plus d'un arrêt
      if (lastSegment.type === 'walking' && lastSegment.stops.length > 1) {
        // Récupérer le dernier arrêt du segment de marche à pied
        const lastStop = lastSegment.stops[lastSegment.stops.length - 1];

        // Ajouter un segment d'arrivée pour le dernier arrêt
        result.push({
          type: 'arrival',
          ligne: null,
          color: lastArret.color,
          stops: [lastStop],
          departureTime: null,
          arrivalTime: lastStop.time,
        });
      }
    }

    return result;
  }, [arrets]);

  if (arrets.length === 0) {
    return <div className="text-gray-500">Aucun arrêt à afficher</div>;
  }

  // Helper function to render the appropriate icon based on line type
  const renderLineIcon = (ligne: string | null, size: number = 12) => {
    if (!ligne || ligne === 'Départ' || ligne === 'Arrivée') {
      return null;
    }
    if (ligne === 'Marche à pied') {
      return <Footprints size={size} />;
    }
    return <Bus size={size} />;
  };

  // Helper function to render time information
  const renderTimeInfo = (
    time: string | null,
    nextscheduletime: string | null,
    isWalking: boolean = false,
    stop: Stop | null = null,
    nextStop: Stop | null = null,
    nextLine: string | null = null,
  ) => {
    if ((!time && !nextscheduletime) || isWalking) {
      return null;
    }

    if (
      stop?.nomArret === nextStop?.nomArret &&
      !isWalking &&
      stop &&
      nextStop &&
      nextLine
    ) {
      return (
        <div className="flex items-center gap-2 text-xs text-gray-500 mt-1">
          <span>Marche à pied vers la ligne {nextLine}</span>
        </div>
      );
    }

    return (
      <div className="flex gap-2 text-xs text-gray-500 mt-1">
        {time && (
          <div className="flex items-center gap-1">
            <MapPin size={12} />
            <span>Arrivée: {time}</span>
          </div>
        )}
        {nextscheduletime && (
          <>
            {time && '-'}
            <div className="flex items-center gap-1">
              <Clock size={12} />
              <span>Prochain passage: {nextscheduletime}</span>
            </div>
          </>
        )}
      </div>
    );
  };

  // Helper function to render a line segment between stops
  const renderLineSegment = (
    color: string | null,
    isWalking: boolean = false,
    stop: Stop | null = null,
    nextStop: Stop | null = null,
  ) => {
    const lineStyle = {
      backgroundColor: isWalking
        ? 'transparent'
        : color
        ? `#${color}`
        : '#9CA3AF',
      borderLeft: isWalking ? '2px dashed #9CA3AF' : 'none',
    };

    if (stop?.nomArret === nextStop?.nomArret && !isWalking) {
      lineStyle.borderLeft = '2px dotted #9CA3AF';
      lineStyle.backgroundColor = 'transparent';
    }

    return (
      <div
        className="absolute left-[5px] top-7 bottom-[0px] w-0.5"
        style={lineStyle}
      ></div>
    );
  };

  return (
    <div className="flex flex-col relative">
      {segments.map((segment, segmentIndex) => {
        const isLast = segmentIndex === segments.length - 1;

        const lineColor = segment.color;
        const stopsCount = segment.stops.length;
        const nextSegment = !isLast ? segments[segmentIndex + 1] : null;

        // Departure point
        if (segment.type === 'departure') {
          const stop = segment.stops[0];
          const nextIsWalking = nextSegment?.type === 'walking';

          return (
            <div
              key={`departure-${segmentIndex}`}
              className="flex gap-2 py-2 relative"
            >
              {/* Line segment to next stop */}
              {renderLineSegment(
                nextSegment?.color || lineColor,
                nextIsWalking,
                stop.stop,
                nextSegment?.stops[0]?.stop,
              )}

              <div className="flex flex-col items-center z-10">
                <div
                  className="w-3 h-3 rounded-full"
                  style={{
                    backgroundColor: lineColor ? `#${lineColor}` : '#000',
                  }}
                ></div>
              </div>
              <div className="flex flex-col">
                <span className="font-medium">{stop.stop.nomArret}</span>
                <span className="text-xs text-gray-500">Départ</span>

                {/* Si le segment suivant est une marche à pied, on l'affiche ici */}
                {nextIsWalking && nextSegment && (
                  <div className="flex flex-col mt-1">
                    <div className="flex items-center gap-1 text-xs text-gray-500">
                      <Footprints size={12} />
                      <span>
                        Marche à pied vers{' '}
                        {
                          nextSegment.stops[nextSegment.stops.length - 1].stop
                            .nomArret
                        }
                      </span>
                    </div>
                    {nextSegment.departureTime && nextSegment.arrivalTime && (
                      <div className="flex items-center gap-1 text-xs text-gray-500 mt-1">
                        <Clock size={12} />
                        <span>
                          {nextSegment.departureTime} →{' '}
                          {nextSegment.arrivalTime}
                        </span>
                      </div>
                    )}
                  </div>
                )}
              </div>
            </div>
          );
        }

        // Transport segment
        if (segment.type === 'transport') {
          const firstStop = segment.stops[0];
          const lastStop = segment.stops[stopsCount - 1];

          // Transport segment with exactly 2 stops
          if (stopsCount === 2) {
            return (
              <React.Fragment key={`transport-simple-${segmentIndex}`}>
                {/* First stop */}
                <div className="flex gap-2 py-2 relative">
                  {/* Line segment connecting to next stop */}
                  {renderLineSegment(
                    lineColor,
                    false,
                    firstStop.stop,
                    lastStop.stop,
                  )}

                  <div className="flex flex-col items-center z-10">
                    <div
                      className="w-3 h-3 rounded-full"
                      style={{
                        backgroundColor: lineColor ? `#${lineColor}` : '#000',
                      }}
                    ></div>
                  </div>
                  <div className="flex flex-col">
                    <span className="font-medium">
                      {firstStop.stop.nomArret}
                    </span>
                    <div className="flex items-center gap-1 text-xs text-gray-500">
                      {renderLineIcon(segment.ligne, 12)}
                      <span>{segment.ligne}</span>
                    </div>
                    {renderTimeInfo(firstStop.time, firstStop.nextscheduletime)}
                  </div>
                </div>

                {/* Last stop */}
                <div className="flex gap-2 py-2 relative">
                  {/* Line segment to next segment */}
                  {!isLast &&
                    renderLineSegment(
                      nextSegment?.color || null,
                      nextSegment?.type === 'walking',
                      lastStop.stop,
                      nextSegment?.stops[0]?.stop,
                    )}

                  <div className="flex flex-col items-center z-10">
                    <div
                      className="w-3 h-3 rounded-full"
                      style={{
                        backgroundColor: segment.color
                          ? `#${segment.color}`
                          : '#0FF',
                      }}
                    ></div>
                  </div>
                  <div className="flex flex-col">
                    <span className="font-medium">
                      {lastStop.stop.nomArret}
                    </span>
                    {nextSegment?.type != 'walking' &&
                      renderTimeInfo(
                        lastStop.time,
                        lastStop.nextscheduletime,
                        false,
                        lastStop.stop,
                        nextSegment?.stops[0]?.stop,
                        nextSegment?.ligne,
                      )}

                    {/* Si le segment suivant est une marche à pied, on l'affiche ici */}
                    {nextSegment?.type === 'walking' && (
                      <div className="flex flex-col mt-1">
                        <div className="flex items-center gap-1 text-xs text-gray-500">
                          <Footprints size={12} />
                          <span>
                            Marche à pied vers{' '}
                            {
                              nextSegment.stops[nextSegment.stops.length - 1]
                                .stop.nomArret
                            }
                          </span>
                        </div>
                        {nextSegment.departureTime &&
                          nextSegment.arrivalTime && (
                            <div className="flex items-center gap-1 text-xs text-gray-500 mt-1">
                              <Clock size={12} />
                              <span>
                                {nextSegment.departureTime} →{' '}
                                {nextSegment.arrivalTime}
                              </span>
                            </div>
                          )}
                      </div>
                    )}
                  </div>
                </div>
              </React.Fragment>
            );
          }

          // Transport segment with more than 2 stops (use accordion)
          return (
            <React.Fragment key={`transport-group-${segmentIndex}`}>
              <Accordion type="single" collapsible className="w-full">
                <AccordionItem
                  value={`item-${segmentIndex}`}
                  className="border-0"
                >
                  <div className="flex gap-2 relative">
                    {/* Line segment connecting to accordion content */}
                    {renderLineSegment(
                      lineColor,
                      false,
                      firstStop.stop,
                      lastStop.stop,
                    )}

                    <div className="flex flex-col items-center z-10">
                      <div
                        className="w-3 h-3 rounded-full"
                        style={{
                          backgroundColor: lineColor ? `#${lineColor}` : '#000',
                        }}
                      ></div>
                    </div>
                    <div className="flex-1">
                      <AccordionTrigger className="py-2 hover:no-underline">
                        <div className="flex flex-col items-start text-left">
                          <span className="font-medium">
                            {firstStop.stop.nomArret}
                          </span>
                          <div className="flex items-center gap-2">
                            <div
                              className="flex items-center gap-1 rounded-full px-3 py-1"
                              style={{
                                backgroundColor: lineColor
                                  ? `#${lineColor}20`
                                  : 'rgba(0, 0, 0, 0.1)',
                                color: lineColor ? `#${lineColor}` : 'inherit',
                              }}
                            >
                              {renderLineIcon(segment.ligne, 14)}
                              <span className="text-sm">{segment.ligne}</span>
                            </div>
                            <span className="text-sm text-gray-500">
                              {stopsCount} arrêts
                            </span>
                          </div>
                          <div className="flex items-center gap-1 mt-1">
                            <span className="font-medium">
                              {firstStop.stop.nomArret}
                            </span>
                            <ChevronRight size={14} className="text-gray-400" />
                            <span className="font-medium">
                              {lastStop.stop.nomArret}
                            </span>
                          </div>
                          {segment.departureTime && segment.arrivalTime && (
                            <div className="flex items-center gap-1 text-xs text-gray-500 mt-1">
                              <Clock size={12} />
                              <span>Départ: {segment.departureTime}</span>
                              <span className="mx-1">→</span>
                              <span>Arrivée: {segment.arrivalTime}</span>
                            </div>
                          )}
                        </div>
                      </AccordionTrigger>

                      <AccordionContent>
                        <div
                          className="ml-2 border-l-2 pl-4 py-2"
                          style={{
                            borderColor: lineColor
                              ? `#${lineColor}`
                              : '#9CA3AF',
                            borderStyle: 'dashed',
                          }}
                        >
                          {segment.stops.map((stop, index) => (
                            <div key={index} className="flex flex-col py-1">
                              <div className="flex items-center gap-2">
                                {index > 0 &&
                                index < segment.stops.length - 1 ? (
                                  <Circle
                                    size={8}
                                    style={{
                                      color: lineColor
                                        ? `#${lineColor}`
                                        : '#9CA3AF',
                                    }}
                                  />
                                ) : (
                                  <div
                                    className="w-2 h-2 rounded-full"
                                    style={{
                                      backgroundColor: lineColor
                                        ? `#${lineColor}`
                                        : '#000',
                                    }}
                                  ></div>
                                )}
                                <span
                                  className={
                                    index === 0 ||
                                    index === segment.stops.length - 1
                                      ? 'font-medium'
                                      : ''
                                  }
                                >
                                  {stop.stop.nomArret}
                                </span>
                                {stop.time && (
                                  <span className="text-xs text-gray-500">
                                    {stop.time}
                                  </span>
                                )}
                              </div>
                            </div>
                          ))}
                        </div>
                      </AccordionContent>
                    </div>
                  </div>
                </AccordionItem>
              </Accordion>

              {/* Last stop of the group */}
              <div className="flex gap-2 py-2 relative">
                {/* Line segment to next group */}
                {!isLast &&
                  renderLineSegment(
                    nextSegment?.color || null,
                    nextSegment?.type === 'walking',
                    lastStop.stop,
                    nextSegment?.stops[0]?.stop,
                  )}

                <div className="flex flex-col items-center z-10">
                  <div
                    className="w-3 h-3 rounded-full"
                    style={{
                      backgroundColor: segment?.color
                        ? `#${segment.color}`
                        : lineColor
                        ? `#${lineColor}`
                        : '#000',
                    }}
                  ></div>
                </div>
                <div className="flex-1">
                  <div className="py-2">
                    <span className="font-medium">
                      {lastStop.stop.nomArret}
                    </span>
                    {nextSegment?.type != 'walking' &&
                      renderTimeInfo(
                        lastStop.time,
                        lastStop.nextscheduletime,
                        false,
                        lastStop.stop,
                        nextSegment?.stops[0]?.stop,
                        nextSegment?.ligne,
                      )}

                    {/* Si le segment suivant est une marche à pied, on l'affiche ici */}
                    {nextSegment?.type === 'walking' && (
                      <div className="flex flex-col mt-1">
                        <div className="flex items-center gap-1 text-xs text-gray-500">
                          <Footprints size={12} />
                          <span>
                            Marche à pied vers{' '}
                            {
                              nextSegment.stops[nextSegment.stops.length - 1]
                                .stop.nomArret
                            }
                          </span>
                        </div>
                        {nextSegment.departureTime &&
                          nextSegment.arrivalTime && (
                            <div className="flex items-center gap-1 text-xs text-gray-500 mt-1">
                              <Clock size={12} />
                              <span>
                                {nextSegment.departureTime} →{' '}
                                {nextSegment.arrivalTime}
                              </span>
                            </div>
                          )}
                      </div>
                    )}
                  </div>
                </div>
              </div>
            </React.Fragment>
          );
        }

        if (segment.type === 'arrival') {
          const stop = segment.stops[segment.stops.length - 1];
          return (
            <div
              key={`arrival-${segmentIndex}`}
              className="flex gap-2 py-2 relative"
            >
              <div className="flex flex-col items-center z-10">
                <div
                  className="w-3 h-3 rounded-full"
                  style={{
                    backgroundColor: lineColor ? `#${lineColor}` : '#000',
                  }}
                ></div>
              </div>
              <div className="flex flex-col">
                <span className="font-medium">{stop.stop.nomArret}</span>
                <span className="text-xs text-gray-500">Arrivée</span>
                {renderTimeInfo(stop.time, stop.nextscheduletime)}
              </div>
            </div>
          );
        }

        return null;
      })}
    </div>
  );
};

export default ItineraryAccordion;
