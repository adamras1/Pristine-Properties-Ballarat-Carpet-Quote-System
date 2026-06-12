import { useState, useEffect, useCallback } from 'react';
import { Settings, Loader2, AlertCircle, WashingMachine } from 'lucide-react';
import { supabase } from './lib/supabase';
import { Room, RoomCategory, HallwayEntry, HallwaySize, PricingSettings, CATEGORIES } from './types';
import Navigation from './components/Navigation';
import RoomList from './components/RoomList';
import Hallway from './components/Hallway';
import Stairs from './components/Stairs';
import JimsLead from './components/JimsLead';
import PriceSettings from './components/PriceSettings';
import Summary from './components/Summary';

const makeRoom = (name: string, index: number): Room => ({
  id: crypto.randomUUID(),
  name: `${name} ${index + 1}`,
  length: '',
  width: '',
});

const makeHallwayEntry = (index: number): HallwayEntry => ({
  id: crypto.randomUUID(),
  name: `Hallway ${index + 1}`,
  size: null,
});

const buildDefaultRooms = (): Record<Exclude<RoomCategory, 'hallway' | 'stairs' | 'jimslead'>, Room[]> => ({
  bedrooms: [makeRoom('Bedroom', 0)],
  lounge: [makeRoom('Lounge', 0)],
});

export default function App() {
  const [activeCategory, setActiveCategory] = useState<RoomCategory>('bedrooms');
  const [rooms, setRooms] = useState<Record<Exclude<RoomCategory, 'hallway' | 'stairs' | 'jimslead'>, Room[]>>(buildDefaultRooms());
  const [hallwayEntries, setHallwayEntries] = useState<HallwayEntry[]>([makeHallwayEntry(0)]);
  const [stairStepCount, setStairStepCount] = useState(0);
  const [settings, setSettings] = useState<PricingSettings | null>(null);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');
  const [showSettings, setShowSettings] = useState(false);
  const [jimsLeadChecked, setJimsLeadChecked] = useState(false);
  const [jimsLeadSubChecked, setJimsLeadSubChecked] = useState(false);

  useEffect(() => {
    const load = async () => {
      const { data, error } = await supabase
        .from('pricing_settings')
        .select('*')
        .maybeSingle();

      if (error) {
        setLoadError('Could not load pricing settings.');
      } else if (data) {
        setSettings(data as PricingSettings);
      }
      setLoading(false);
    };
    load();
  }, []);

  const handleRoomChange = useCallback(
    (id: string, field: keyof Room, value: string) => {
      const cat = activeCategory as Exclude<RoomCategory, 'hallway' | 'stairs' | 'jimslead'>;
      setRooms((prev) => ({
        ...prev,
        [cat]: prev[cat].map((r) =>
          r.id === id ? { ...r, [field]: value } : r
        ),
      }));
    },
    [activeCategory]
  );

  const handleAddRoom = useCallback(() => {
    const cat = CATEGORIES.find((c) => c.id === activeCategory)!;
    const key = activeCategory as Exclude<RoomCategory, 'hallway' | 'stairs' | 'jimslead'>;
    setRooms((prev) => ({
      ...prev,
      [key]: [
        ...prev[key],
        makeRoom(cat.defaultRoomName, prev[key].length),
      ],
    }));
  }, [activeCategory]);

  const handleRemoveRoom = useCallback(
    (id: string) => {
      const key = activeCategory as Exclude<RoomCategory, 'hallway' | 'stairs' | 'jimslead'>;
      setRooms((prev) => ({
        ...prev,
        [key]: prev[key].filter((r) => r.id !== id),
      }));
    },
    [activeCategory]
  );

  const handleHallwayChange = useCallback((id: string, field: 'name' | 'size', value: string | HallwaySize) => {
    setHallwayEntries((prev) =>
      prev.map((e) => (e.id === id ? { ...e, [field]: value } : e))
    );
  }, []);

  const handleAddHallway = useCallback(() => {
    setHallwayEntries((prev) => [...prev, makeHallwayEntry(prev.length)]);
  }, []);

  const handleRemoveHallway = useCallback((id: string) => {
    setHallwayEntries((prev) => prev.filter((e) => e.id !== id));
  }, []);

  const handleReset = () => {
    setRooms(buildDefaultRooms());
    setHallwayEntries([makeHallwayEntry(0)]);
    setStairStepCount(0);
    setJimsLeadChecked(false);
    setJimsLeadSubChecked(false);
  };

  const roomCounts = Object.fromEntries(
    CATEGORIES.map((cat) => {
      if (cat.id === 'jimslead') {
        return [cat.id, jimsLeadChecked ? 1 : 0];
      }
      if (cat.id === 'hallway') {
        return [cat.id, hallwayEntries.filter((e) => e.size !== null).length];
      }
      if (cat.id === 'stairs') {
        return [cat.id, stairStepCount > 0 ? 1 : 0];
      }
      const key = cat.id as Exclude<RoomCategory, 'hallway' | 'stairs' | 'jimslead'>;
      return [
        cat.id,
        rooms[key].filter((r) => {
          const l = parseFloat(r.length) || 0;
          const w = parseFloat(r.width) || 0;
          return l > 0 && w > 0;
        }).length,
      ];
    })
  ) as Record<RoomCategory, number>;

  const activeCategoryConfig = CATEGORIES.find((c) => c.id === activeCategory)!;

  if (loading) {
    return (
      <div className="min-h-screen bg-slate-100 flex items-center justify-center">
        <div className="flex flex-col items-center gap-3">
          <Loader2 size={28} className="text-teal-500 animate-spin" />
          <p className="text-slate-500 text-sm">Loading calculator...</p>
        </div>
      </div>
    );
  }

  if (loadError || !settings) {
    return (
      <div className="min-h-screen bg-slate-100 flex items-center justify-center p-4">
        <div className="bg-white rounded-2xl p-6 max-w-sm w-full text-center shadow-lg">
          <AlertCircle size={32} className="text-red-400 mx-auto mb-3" />
          <p className="text-slate-600 text-sm">{loadError || 'Settings not found.'}</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-slate-100 flex items-center justify-center p-4">
      <div
        className="w-full max-w-md bg-white rounded-2xl shadow-xl overflow-hidden flex flex-col"
        style={{ minHeight: '600px', maxHeight: '90vh' }}
      >
        <header className="bg-gradient-to-r from-teal-700 to-teal-500 px-5 py-4 flex items-center justify-between flex-shrink-0">
          <div className="flex items-center gap-3">
            <div className="bg-white/20 rounded-lg p-1.5">
              <WashingMachine size={20} className="text-white" />
            </div>
            <div>
              <h1 className="text-white font-bold text-base leading-tight">Pristine Properties Ballarat</h1>
              <p className="text-teal-100 text-xs">Carpet Cleaning Quote System</p>
            </div>
          </div>
          <button
            onClick={() => setShowSettings(true)}
            className="bg-white/20 hover:bg-white/30 transition-colors rounded-lg p-2 text-white"
            title="Pricing Settings"
          >
            <Settings size={18} />
          </button>
        </header>

        <div className="bg-teal-50 border-b border-teal-100 px-5 py-2 flex-shrink-0">
          <div className="flex items-center justify-between text-xs text-teal-700">
            <span className="font-medium">Rate:</span>
            <span className="font-bold">
              {settings.currency_symbol}{settings.price_per_sqm.toFixed(2)} / m²
              {settings.minimum_charge > 0 && (
                <span className="font-normal text-teal-500 ml-2">
                  · min. {settings.currency_symbol}{settings.minimum_charge.toFixed(2)}
                </span>
              )}
            </span>
          </div>
        </div>

        <Navigation
          active={activeCategory}
          onChange={setActiveCategory}
          roomCounts={roomCounts}
        />

        <div className="flex-1 overflow-y-auto">
          {activeCategory === 'jimslead' ? (
            <JimsLead
              checked={jimsLeadChecked}
              subChecked={jimsLeadSubChecked}
              currencySymbol={settings.currency_symbol}
              onChange={setJimsLeadChecked}
              onSubChange={setJimsLeadSubChecked}
            />
          ) : activeCategory === 'hallway' ? (
            <Hallway
              entries={hallwayEntries}
              currencySymbol={settings.currency_symbol}
              onAdd={handleAddHallway}
              onRemove={handleRemoveHallway}
              onChange={handleHallwayChange}
            />
          ) : activeCategory === 'stairs' ? (
            <Stairs
              stepCount={stairStepCount}
              currencySymbol={settings.currency_symbol}
              onChange={setStairStepCount}
            />
          ) : (
            <RoomList
              category={activeCategoryConfig}
              rooms={rooms[activeCategory as Exclude<RoomCategory, 'hallway' | 'stairs' | 'jimslead'>]}
              pricePerSqm={settings.price_per_sqm}
              currencySymbol={settings.currency_symbol}
              onAdd={handleAddRoom}
              onRemove={handleRemoveRoom}
              onChange={handleRoomChange}
            />
          )}
        </div>

        <Summary
          rooms={rooms}
          hallwayEntries={hallwayEntries}
          stairStepCount={stairStepCount}
          settings={settings}
          jimsLeadChecked={jimsLeadChecked}
          jimsLeadSubChecked={jimsLeadSubChecked}
          onReset={handleReset}
        />
      </div>

      {showSettings && (
        <PriceSettings
          settings={settings}
          onClose={() => setShowSettings(false)}
          onSave={(updated) => setSettings(updated)}
        />
      )}
    </div>
  );
}
