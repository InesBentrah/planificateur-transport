import React, {
  useEffect,
  useState,
  useRef,
  useCallback,
  type KeyboardEvent,
} from 'react';
import {
  CommandGroup,
  CommandItem,
  CommandList,
  CommandInput,
} from './ui/command';
import { Command as CommandPrimitive } from 'cmdk';
import { Skeleton } from './ui/skeleton';
import { Check } from 'lucide-react';
import { cn } from '@/lib/utils';
import { StopRep } from '@/types/StopRep';
import parseCoordinates from '@/utils/parseCoordinates';

type AutoCompleteProps = {
  fetchOptions: (query: string) => Promise<StopRep[]>;
  emptyMessage: string;
  value: StopRep | null;
  onValueChange?: (value: StopRep | null) => void;
  disabled?: boolean;
  placeholder?: string;
  inputClassName?: string;
};

/**
 * Composant d'auto-complétion permettant à l'utilisateur de rechercher et de sélectionner
 * un arrêt parmi une liste d'options récupérées dynamiquement, ou de saisir des coordonnées.
 * Il affiche des suggestions basées sur la saisie de l'utilisateur et gère la sélection.
 * @param props - Les propriétés du composant.
 * @returns Le composant d'auto-complétion.
 */
export const AutoComplete = ({
  fetchOptions,
  placeholder,
  emptyMessage,
  value,
  onValueChange,
  disabled,
  inputClassName,
}: AutoCompleteProps) => {
  const inputRef = useRef<HTMLInputElement>(null);
  const containerRef = useRef<HTMLDivElement>(null);
  const [isOpen, setOpen] = useState(false);
  const [selected, setSelected] = useState<StopRep | null>(value);
  const [inputValue, setInputValue] = useState<string>(value?.lname ?? '');
  const [options, setOptions] = useState<StopRep[]>([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (inputValue && !loading) {
      setLoading(true);
      fetchOptions(inputValue)
        .then((results) => {
          setOptions(results);
        })
        .catch(() => {
          console.error('Error fetching options');
          setOptions([]);
        })
        .finally(() => {
          setLoading(false);
        });
    } else {
      setOptions([]);
    }
  }, [inputValue, fetchOptions]);

  const handleKeyDown = useCallback(
    (event: KeyboardEvent<HTMLDivElement>) => {
      if (!inputRef.current) return;
      if (event.key === 'Enter' && inputValue) {
        const optionToSelect = options.find(
          (option) => option.lname === inputValue,
        );
        if (optionToSelect) {
          setSelected(optionToSelect);
          onValueChange?.(optionToSelect);
        } else {
          // Vérifier si c'est une saisie de coordonnées
          const coords = parseCoordinates(inputValue);
          if (coords) {
            const stop: StopRep = {
              lname: `(${coords.latitude}, ${coords.longitude})`,
              latitude: coords.latitude,
              longitude: coords.longitude,
            };
            setSelected(stop);
            onValueChange?.(stop);
            setOpen(false);
          }
          // Sinon, ne rien faire ou afficher une erreur
        }
      }
      if (event.key === 'Escape') inputRef.current.blur();
    },
    [options, inputValue, onValueChange],
  );

  const handleSelectOption = useCallback(
    (selectedOption: StopRep) => {
      setInputValue(selectedOption.lname);
      setSelected(selectedOption);
      onValueChange?.(selectedOption);
      setTimeout(() => inputRef?.current?.blur(), 0);
      setOpen(false);
    },
    [onValueChange],
  );

  const handleClickOutside = useCallback(
    (event: MouseEvent) => {
      if (
        containerRef.current &&
        !containerRef.current.contains(event.target as Node) &&
        isOpen
      ) {
        setTimeout(() => {
          setOpen(false);
          if (inputRef.current?.value === '') {
            setInputValue('');
            setSelected(null);
            onValueChange?.(null);
          } else {
            setInputValue(selected?.lname ?? '');
          }
        }, 0);
      }
    },
    [isOpen],
  );

  useEffect(() => {
    document.addEventListener('mousedown', handleClickOutside as EventListener);
    return () => {
      document.removeEventListener('mousedown', handleClickOutside);
    };
  }, [handleClickOutside]);

  useEffect(() => {
    if (value) {
      setInputValue(value.lname);
      setSelected(value);
    } else {
      setInputValue('');
      setSelected(null);
    }
  }, [value]);

  const coords = parseCoordinates(inputValue);

  return (
    <div ref={containerRef} className="relative w-full">
      <CommandPrimitive onKeyDown={handleKeyDown} shouldFilter={false}>
        <div>
          <CommandInput
            ref={inputRef}
            value={inputValue}
            onValueChange={setInputValue}
            onFocus={() => {
              setOpen(true);
            }}
            placeholder={placeholder}
            disabled={disabled}
            className={cn('text-base', inputClassName)}
          />
        </div>
        <div className="relative mt-1">
          <div
            className={cn(
              'animate-in fade-in-0 zoom-in-95 absolute top-0 z-20 w-full rounded-xl bg-popover outline-none',
              isOpen ? 'block' : 'hidden',
            )}
          >
            <CommandList className="rounded-lg border shadow-md">
              {loading ? (
                <CommandPrimitive.Loading>
                  <div className="p-1">
                    <Skeleton className="h-8 w-full" />
                  </div>
                </CommandPrimitive.Loading>
              ) : null}
              {options.length > 0 && !loading ? (
                <CommandGroup>
                  {options.map((option) => (
                    <CommandItem
                      key={JSON.stringify(option)}
                      value={JSON.stringify(option)}
                      onSelect={() => handleSelectOption(option)}
                      className={cn(
                        'flex w-full items-center gap-2',
                        selected === option ? 'pl-8' : null,
                        !option.connections && 'italic',
                      )}
                    >
                      {JSON.stringify(selected) === JSON.stringify(option) ? (
                        <Check className="w-4" />
                      ) : null}
                      {option.lname}
                      {(option.connections ?? []).length > 0 ? (
                        <span className="ml-auto text-xs text-muted-foreground">
                          {option.connections?.join(', ') ?? ''}
                        </span>
                      ) : null}
                    </CommandItem>
                  ))}
                </CommandGroup>
              ) : null}
              {coords && (
                <CommandGroup>
                  <CommandItem
                    onMouseDown={() => {
                      const stop: StopRep = {
                        lname: `Coordonnées (${coords.latitude}, ${coords.longitude})`,
                        latitude: coords.latitude,
                        longitude: coords.longitude,
                      };
                      setSelected(stop);
                      onValueChange?.(stop);
                      setOpen(false);
                    }}
                  >
                    Utiliser ces coordonnées : {coords.latitude},{' '}
                    {coords.longitude}
                  </CommandItem>
                </CommandGroup>
              )}
              {!loading && options.length === 0 && inputValue.length > 0 ? (
                <CommandPrimitive.Empty className="select-none rounded-sm px-2 py-3 text-center text-sm">
                  {emptyMessage}
                </CommandPrimitive.Empty>
              ) : null}
              {!loading && inputValue.length == 0 && (
                <CommandPrimitive.Empty className="select-none rounded-sm px-2 py-3 text-center text-sm">
                  Tapez un nom d&apos;arrêt pour le sélectioner ou rentrer des
                  coordonnées.
                </CommandPrimitive.Empty>
              )}
            </CommandList>
          </div>
        </div>
      </CommandPrimitive>
    </div>
  );
};
