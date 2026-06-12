export type RoomCategory = 'bedrooms' | 'lounge' | 'hallway' | 'stairs' | 'jimslead';

export type HallwaySize = 'small' | 'large' | null;

export interface HallwayEntry {
  id: string;
  name: string;
  size: HallwaySize;
}

export interface Room {
  id: string;
  name: string;
  length: string;
  width: string;
}

export interface PricingSettings {
  id: string;
  price_per_sqm: number;
  minimum_charge: number;
  currency_symbol: string;
}

export interface CategoryConfig {
  id: RoomCategory;
  label: string;
  icon: string;
  defaultRoomName: string;
  hint?: string;
}

export const CATEGORIES: CategoryConfig[] = [
  { id: 'bedrooms', label: 'Bedrooms', icon: 'bed', defaultRoomName: 'Bedroom' },
  { id: 'lounge', label: 'Lounge', icon: 'sofa', defaultRoomName: 'Lounge' },
  { id: 'hallway', label: 'Hallway', icon: 'door-open', defaultRoomName: 'Hallway' },
  {
    id: 'stairs',
    label: 'Stairs',
    icon: 'arrow-up',
    defaultRoomName: 'Staircase',
    hint: 'Measure total tread area: no. of steps × step width × step depth',
  },
  {
    id: 'jimslead',
    label: "Jim's Lead",
    icon: 'star',
    defaultRoomName: 'Area',
  },
];
