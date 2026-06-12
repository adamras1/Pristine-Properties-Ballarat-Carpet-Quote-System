import { Trash2 } from 'lucide-react';
import { Room } from '../types';

interface RoomCardProps {
  room: Room;
  index: number;
  pricePerSqm: number;
  currencySymbol: string;
  onChange: (id: string, field: keyof Room, value: string) => void;
  onRemove: (id: string) => void;
  canRemove: boolean;
}

export default function RoomCard({
  room,
  index,
  pricePerSqm,
  currencySymbol,
  onChange,
  onRemove,
  canRemove,
}: RoomCardProps) {
  const length = parseFloat(room.length) || 0;
  const width = parseFloat(room.width) || 0;
  const area = length * width;
  const price = area * pricePerSqm;

  return (
    <div className="bg-white rounded-xl border border-slate-200 p-4 shadow-sm">
      <div className="flex items-center justify-between mb-3">
        <input
          type="text"
          value={room.name}
          onChange={(e) => onChange(room.id, 'name', e.target.value)}
          className="text-sm font-semibold text-slate-700 bg-transparent border-b border-transparent hover:border-slate-300 focus:border-teal-500 focus:outline-none px-0 py-0.5 w-full max-w-[160px]"
          placeholder={`Room ${index + 1}`}
        />
        {canRemove && (
          <button
            onClick={() => onRemove(room.id)}
            className="text-slate-400 hover:text-red-500 transition-colors ml-2 flex-shrink-0"
          >
            <Trash2 size={16} />
          </button>
        )}
      </div>

      <div className="grid grid-cols-2 gap-3 mb-3">
        <div>
          <label className="block text-[11px] font-medium text-slate-500 mb-1 uppercase tracking-wide">
            Length (m)
          </label>
          <input
            type="number"
            min="0"
            step="0.1"
            value={room.length}
            onChange={(e) => onChange(room.id, 'length', e.target.value)}
            className="w-full border border-slate-200 rounded-lg px-3 py-2 text-sm text-slate-700 focus:outline-none focus:ring-2 focus:ring-teal-400 focus:border-transparent"
            placeholder="0.00"
          />
        </div>
        <div>
          <label className="block text-[11px] font-medium text-slate-500 mb-1 uppercase tracking-wide">
            Width (m)
          </label>
          <input
            type="number"
            min="0"
            step="0.1"
            value={room.width}
            onChange={(e) => onChange(room.id, 'width', e.target.value)}
            className="w-full border border-slate-200 rounded-lg px-3 py-2 text-sm text-slate-700 focus:outline-none focus:ring-2 focus:ring-teal-400 focus:border-transparent"
            placeholder="0.00"
          />
        </div>
      </div>

      <div className="flex items-center justify-between bg-slate-50 rounded-lg px-3 py-2 border border-slate-100">
        <div className="flex items-center gap-3">
          <div>
            <p className="text-[10px] text-slate-400 uppercase tracking-wide font-medium">Area</p>
            <p className="text-sm font-semibold text-slate-700">
              {area > 0 ? `${area.toFixed(2)} m²` : '—'}
            </p>
          </div>
        </div>
        <div className="text-right">
          <p className="text-[10px] text-slate-400 uppercase tracking-wide font-medium">Price</p>
          <p className={`text-sm font-bold ${price > 0 ? 'text-teal-600' : 'text-slate-400'}`}>
            {price > 0 ? `${currencySymbol}${price.toFixed(2)}` : '—'}
          </p>
        </div>
      </div>
    </div>
  );
}
