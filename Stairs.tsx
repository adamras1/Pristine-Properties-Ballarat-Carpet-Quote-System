import { Minus, Plus } from 'lucide-react';

export const STAIRS_RATE_PER_STEP = 5;

interface StairsProps {
  stepCount: number;
  currencySymbol: string;
  onChange: (count: number) => void;
}

export default function Stairs({ stepCount, currencySymbol, onChange }: StairsProps) {
  const total = stepCount * STAIRS_RATE_PER_STEP;

  const handleInput = (value: string) => {
    const num = parseInt(value, 10);
    if (!isNaN(num) && num >= 0) {
      onChange(num);
    } else if (value === '') {
      onChange(0);
    }
  };

  return (
    <div className="flex-1 overflow-y-auto p-4">
      <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm">
        <div className="mb-5">
          <h3 className="text-sm font-semibold text-slate-700 mb-1">Number of Steps</h3>
          <p className="text-xs text-slate-400">{currencySymbol}{STAIRS_RATE_PER_STEP.toFixed(2)} per step</p>
        </div>

        <div className="flex items-center gap-3 mb-5">
          <button
            onClick={() => onChange(Math.max(0, stepCount - 1))}
            className="w-10 h-10 rounded-full border-2 border-slate-200 flex items-center justify-center text-slate-500 hover:border-teal-400 hover:text-teal-600 transition-all active:scale-95"
          >
            <Minus size={16} />
          </button>

          <input
            type="number"
            min="0"
            value={stepCount === 0 ? '' : stepCount}
            onChange={(e) => handleInput(e.target.value)}
            placeholder="0"
            className="flex-1 text-center text-3xl font-bold text-slate-700 border-2 border-slate-200 rounded-xl py-3 focus:outline-none focus:border-teal-400 transition-colors"
          />

          <button
            onClick={() => onChange(stepCount + 1)}
            className="w-10 h-10 rounded-full border-2 border-slate-200 flex items-center justify-center text-slate-500 hover:border-teal-400 hover:text-teal-600 transition-all active:scale-95"
          >
            <Plus size={16} />
          </button>
        </div>

        <div className={`rounded-xl p-4 flex items-center justify-between transition-all ${stepCount > 0 ? 'bg-teal-50 border border-teal-100' : 'bg-slate-50 border border-slate-100'}`}>
          <div>
            <p className="text-xs text-slate-400 font-medium">Steps</p>
            <p className={`text-lg font-bold ${stepCount > 0 ? 'text-teal-700' : 'text-slate-300'}`}>{stepCount}</p>
          </div>
          <div className="text-right">
            <p className="text-xs text-slate-400 font-medium">Total</p>
            <p className={`text-2xl font-bold ${stepCount > 0 ? 'text-teal-600' : 'text-slate-300'}`}>
              {currencySymbol}{total.toFixed(2)}
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
