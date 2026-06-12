import { Star } from 'lucide-react';

export const JIMS_LEAD_RATE = 25;
export const JIMS_LEAD_SUB_RATE = 0;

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

interface JimsLeadProps {
  checked: boolean;
  subChecked: boolean;
  currencySymbol: string;
  onChange: (checked: boolean) => void;
  onSubChange: (checked: boolean) => void;
}

export default function JimsLead({ checked, currencySymbol, onChange }: JimsLeadProps) {
  return (
    <div className="flex-1 overflow-y-auto p-4">
      <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm">
        <div className="flex items-center gap-2 mb-4">
          <div className="bg-amber-50 rounded-lg p-1.5">
            <Star size={16} className="text-amber-500" />
          </div>
          <h3 className="text-sm font-semibold text-slate-700">Jim's Lead</h3>
        </div>

        <div
          className="flex items-center justify-between cursor-pointer group"
          onClick={() => onChange(!checked)}
        >
          <div className="flex items-center gap-3">
            <Checkbox checked={checked} onChange={() => onChange(!checked)} />
            <div>
              <p className="text-sm font-medium text-slate-700">Apply flat rate charge</p>
              <p className="text-xs text-slate-400 mt-0.5">Fixed fee for Jim's Lead service</p>
            </div>
          </div>
          <div className={`text-right ml-4 transition-all ${checked ? 'opacity-100' : 'opacity-30'}`}>
            <p className="text-[10px] text-slate-400 uppercase tracking-wide font-medium">Flat Rate</p>
            <p className={`text-lg font-bold ${checked ? 'text-teal-600' : 'text-slate-400'}`}>
              {currencySymbol}{JIMS_LEAD_RATE.toFixed(2)}
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
