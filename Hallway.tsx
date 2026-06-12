import { Plus, Trash2 } from 'lucide-react';
import { HallwayEntry, HallwaySize } from '../types';

export const HALLWAY_SMALL_RATE = 15;
export const HALLWAY_LARGE_RATE = 25;

interface HallwayProps {
  entries: HallwayEntry[];
  currencySymbol: string;
  onAdd: () => void;
  onRemove: (id: string) => void;
  onChange: (id: string, field: 'name' | 'size', value: string | HallwaySize) => void;
}

function Checkbox({ checked, onChange }: { checked: boolean; onChange: () => void }) {
  return (
    <div
      onClick={onChange}
      className={`w-5 h-5 rounded border-2 flex items-center justify-center transition-all flex-shrink-0 cursor-pointer
        ${checked ? 'bg-teal-500 border-teal-500' : 'border-slate-300 hover:border-teal-400'}`}
    >
      {checked && (
        <svg width="11" height="8" viewBox="0 0 11 8" fill="none">
          <path d="M1 4L4 7L10 1" stroke="white" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" />
        </svg>
      )}
    </div>
  );
}

export default function Hallway({ entries, currencySymbol, onAdd, onRemove, onChange }: HallwayProps) {
  return (
    <div className="flex-1 overflow-y-auto p-4 space-y-3">
      {entries.map((entry, index) => (
        <div key={entry.id} className="bg-white rounded-xl border border-slate-200 p-4 shadow-sm">
          <div className="flex items-center justify-between mb-3">
            <input
              type="text"
              value={entry.name}
              onChange={(e) => onChange(entry.id, 'name', e.target.value)}
              className="text-sm font-semibold text-slate-700 bg-transparent border-b border-transparent hover:border-slate-300 focus:border-teal-500 focus:outline-none px-0 py-0.5 w-full max-w-[160px]"
              placeholder={`Hallway ${index + 1}`}
            />
            {entries.length > 1 && (
              <button
                onClick={() => onRemove(entry.id)}
                className="text-slate-400 hover:text-red-500 transition-colors ml-2 flex-shrink-0"
              >
                <Trash2 size={16} />
              </button>
            )}
          </div>

          <div className="grid grid-cols-2 gap-3">
            <label
              className={`flex items-center gap-3 rounded-lg border-2 px-3 py-3 cursor-pointer transition-all
                ${entry.size === 'small' ? 'border-teal-500 bg-teal-50' : 'border-slate-200 hover:border-slate-300'}`}
              onClick={() => onChange(entry.id, 'size', entry.size === 'small' ? null : 'small')}
            >
              <Checkbox
                checked={entry.size === 'small'}
                onChange={() => onChange(entry.id, 'size', entry.size === 'small' ? null : 'small')}
              />
              <div>
                <p className="text-sm font-semibold text-slate-700">Small</p>
                <p className={`text-xs font-bold mt-0.5 ${entry.size === 'small' ? 'text-teal-600' : 'text-slate-400'}`}>
                  {currencySymbol}{HALLWAY_SMALL_RATE.toFixed(2)}
                </p>
              </div>
            </label>

            <label
              className={`flex items-center gap-3 rounded-lg border-2 px-3 py-3 cursor-pointer transition-all
                ${entry.size === 'large' ? 'border-teal-500 bg-teal-50' : 'border-slate-200 hover:border-slate-300'}`}
              onClick={() => onChange(entry.id, 'size', entry.size === 'large' ? null : 'large')}
            >
              <Checkbox
                checked={entry.size === 'large'}
                onChange={() => onChange(entry.id, 'size', entry.size === 'large' ? null : 'large')}
              />
              <div>
                <p className="text-sm font-semibold text-slate-700">Large</p>
                <p className={`text-xs font-bold mt-0.5 ${entry.size === 'large' ? 'text-teal-600' : 'text-slate-400'}`}>
                  {currencySymbol}{HALLWAY_LARGE_RATE.toFixed(2)}
                </p>
              </div>
            </label>
          </div>
        </div>
      ))}

      <button
        onClick={onAdd}
        className="w-full flex items-center justify-center gap-2 border-2 border-dashed border-teal-300 text-teal-600 rounded-xl py-3 text-sm font-medium hover:border-teal-400 hover:bg-teal-50 transition-all"
      >
        <Plus size={16} />
        Add Hallway
      </button>
    </div>
  );
}
