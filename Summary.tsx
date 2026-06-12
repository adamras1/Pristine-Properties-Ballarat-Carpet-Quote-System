import { RotateCcw } from 'lucide-react';
import { Room, RoomCategory, HallwayEntry, CATEGORIES, PricingSettings } from '../types';
import { JIMS_LEAD_RATE } from './JimsLead';
import { HALLWAY_SMALL_RATE, HALLWAY_LARGE_RATE } from './Hallway';
import { STAIRS_RATE_PER_STEP } from './Stairs';

interface SummaryProps {
  rooms: Record<Exclude<RoomCategory, 'hallway' | 'stairs' | 'jimslead'>, Room[]>;
  hallwayEntries: HallwayEntry[];
  stairStepCount: number;
  settings: PricingSettings;
  jimsLeadChecked: boolean;
  jimsLeadSubChecked: boolean;
  onReset: () => void;
}

export default function Summary({ rooms, hallwayEntries, stairStepCount, settings, jimsLeadChecked, onReset }: SummaryProps) {
  const { price_per_sqm, minimum_charge, currency_symbol } = settings;

  const categoryTotals = CATEGORIES.filter((cat) => cat.id !== 'hallway' && cat.id !== 'stairs' && cat.id !== 'jimslead').map((cat) => {
    const key = cat.id as Exclude<RoomCategory, 'hallway' | 'stairs' | 'jimslead'>;
    const catRooms = rooms[key];
    const items = catRooms
      .map((r) => {
        const l = parseFloat(r.length) || 0;
        const w = parseFloat(r.width) || 0;
        const area = l * w;
        return { name: r.name, area, price: area * price_per_sqm };
      })
      .filter((r) => r.area > 0);

    const totalArea = items.reduce((s, r) => s + r.area, 0);
    const totalPrice = items.reduce((s, r) => s + r.price, 0);

    return { category: cat, items, totalArea, totalPrice };
  }).filter((c) => c.items.length > 0);

  const hallwayItems = hallwayEntries.filter((e) => e.size !== null).map((e) => ({
    name: e.name,
    size: e.size!,
    price: e.size === 'small' ? HALLWAY_SMALL_RATE : HALLWAY_LARGE_RATE,
  }));
  const hallwayTotal = hallwayItems.reduce((s, e) => s + e.price, 0);

  const stairsTotal = stairStepCount * STAIRS_RATE_PER_STEP;

  const grandArea = categoryTotals.reduce((s, c) => s + c.totalArea, 0);
  const roomsTotal = Math.max(
    categoryTotals.reduce((s, c) => s + c.totalPrice, 0),
    categoryTotals.length > 0 ? minimum_charge : 0
  );
  const grandPrice =
    roomsTotal +
    hallwayTotal +
    stairsTotal +
    (jimsLeadChecked ? JIMS_LEAD_RATE : 0);

  const hasData = categoryTotals.length > 0 || hallwayItems.length > 0 || stairStepCount > 0 || jimsLeadChecked;

  return (
    <div className="border-t border-slate-200 bg-white">
      {hasData ? (
        <div>
          <div className="px-4 pt-4 pb-1">
            <div className="flex items-center justify-between mb-3">
              <h3 className="text-xs font-semibold text-slate-500 uppercase tracking-wider">Quote Summary</h3>
              <button
                onClick={onReset}
                className="flex items-center gap-1 text-xs text-slate-400 hover:text-red-500 transition-colors"
              >
                <RotateCcw size={12} />
                Reset
              </button>
            </div>

            <div className="space-y-2 max-h-40 overflow-y-auto">
              {categoryTotals.map(({ category, items, totalArea, totalPrice }) => (
                <div key={category.id} className="bg-slate-50 rounded-lg p-2.5">
                  <div className="flex items-center justify-between mb-1.5">
                    <span className="text-xs font-semibold text-slate-600">{category.label}</span>
                    <span className="text-xs font-semibold text-slate-600">
                      {totalArea.toFixed(2)} m² — {currency_symbol}{totalPrice.toFixed(2)}
                    </span>
                  </div>
                  <div className="space-y-0.5">
                    {items.map((item, i) => (
                      <div key={i} className="flex items-center justify-between">
                        <span className="text-[11px] text-slate-400">{item.name}</span>
                        <span className="text-[11px] text-slate-500">
                          {item.area.toFixed(2)} m² · {currency_symbol}{item.price.toFixed(2)}
                        </span>
                      </div>
                    ))}
                  </div>
                </div>
              ))}

              {hallwayItems.length > 0 && (
                <div className="bg-slate-50 rounded-lg p-2.5">
                  <div className="flex items-center justify-between mb-1.5">
                    <span className="text-xs font-semibold text-slate-600">Hallway</span>
                    <span className="text-xs font-semibold text-slate-600">
                      {currency_symbol}{hallwayTotal.toFixed(2)}
                    </span>
                  </div>
                  <div className="space-y-0.5">
                    {hallwayItems.map((item, i) => (
                      <div key={i} className="flex items-center justify-between">
                        <span className="text-[11px] text-slate-400">{item.name}</span>
                        <span className="text-[11px] text-slate-500 capitalize">
                          {item.size} — {currency_symbol}{item.price.toFixed(2)}
                        </span>
                      </div>
                    ))}
                  </div>
                </div>
              )}

              {stairStepCount > 0 && (
                <div className="bg-slate-50 rounded-lg p-2.5">
                  <div className="flex items-center justify-between">
                    <span className="text-xs font-semibold text-slate-600">Stairs</span>
                    <span className="text-xs font-semibold text-slate-600">
                      {stairStepCount} steps — {currency_symbol}{stairsTotal.toFixed(2)}
                    </span>
                  </div>
                </div>
              )}

              {jimsLeadChecked && (
                <div className="bg-amber-50 rounded-lg p-2.5 border border-amber-100">
                  <div className="flex items-center justify-between">
                    <span className="text-xs font-semibold text-amber-700">Jim's Lead</span>
                    <span className="text-xs font-semibold text-amber-700">
                      Flat Rate — {currency_symbol}{JIMS_LEAD_RATE.toFixed(2)}
                    </span>
                  </div>
                </div>
              )}
            </div>
          </div>

          <div className="px-4 py-3 bg-teal-600 mx-4 mb-4 mt-3 rounded-xl flex items-center justify-between">
            <div>
              <p className="text-teal-100 text-xs font-medium">Total Area</p>
              <p className="text-white font-bold text-sm">{grandArea.toFixed(2)} m²</p>
            </div>
            <div className="text-right">
              <p className="text-teal-100 text-xs font-medium">Total Price</p>
              <p className="text-white font-bold text-2xl">{currency_symbol}{grandPrice.toFixed(2)}</p>
            </div>
          </div>

          <div className="px-4 pb-3 flex justify-center">
            <p className="text-[10px] text-slate-400">
              @ {currency_symbol}{price_per_sqm.toFixed(2)}/m²
              {minimum_charge > 0 && ` · min. charge ${currency_symbol}${minimum_charge.toFixed(2)}`}
            </p>
          </div>
        </div>
      ) : (
        <div className="px-4 py-5 text-center">
          <p className="text-xs text-slate-400">Add room dimensions above to see your quote</p>
        </div>
      )}
    </div>
  );
}
