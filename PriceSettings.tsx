import { useState } from 'react';
import { X, Save, Loader2, CheckCircle } from 'lucide-react';
import { supabase } from '../lib/supabase';
import { PricingSettings } from '../types';

interface PriceSettingsProps {
  settings: PricingSettings;
  onClose: () => void;
  onSave: (settings: PricingSettings) => void;
}

export default function PriceSettings({ settings, onClose, onSave }: PriceSettingsProps) {
  const [pricePerSqm, setPricePerSqm] = useState(settings.price_per_sqm.toString());
  const [minimumCharge, setMinimumCharge] = useState(settings.minimum_charge.toString());
  const [currencySymbol, setCurrencySymbol] = useState(settings.currency_symbol);
  const [saving, setSaving] = useState(false);
  const [saved, setSaved] = useState(false);
  const [error, setError] = useState('');

  const handleSave = async () => {
    const parsedPrice = parseFloat(pricePerSqm);
    const parsedMin = parseFloat(minimumCharge) || 0;

    if (isNaN(parsedPrice) || parsedPrice <= 0) {
      setError('Please enter a valid price per m²');
      return;
    }

    setSaving(true);
    setError('');

    const updated: PricingSettings = {
      ...settings,
      price_per_sqm: parsedPrice,
      minimum_charge: parsedMin,
      currency_symbol: currencySymbol || '£',
    };

    const { error: dbError } = await supabase
      .from('pricing_settings')
      .update({
        price_per_sqm: updated.price_per_sqm,
        minimum_charge: updated.minimum_charge,
        currency_symbol: updated.currency_symbol,
        updated_at: new Date().toISOString(),
      })
      .eq('id', settings.id);

    setSaving(false);

    if (dbError) {
      setError('Failed to save. Please try again.');
      return;
    }

    setSaved(true);
    onSave(updated);
    setTimeout(() => {
      setSaved(false);
      onClose();
    }, 800);
  };

  return (
    <div className="fixed inset-0 bg-black/40 backdrop-blur-sm z-50 flex items-end sm:items-center justify-center p-4">
      <div className="bg-white rounded-2xl shadow-2xl w-full max-w-sm">
        <div className="flex items-center justify-between px-5 py-4 border-b border-slate-100">
          <h2 className="text-base font-semibold text-slate-800">Pricing Settings</h2>
          <button onClick={onClose} className="text-slate-400 hover:text-slate-600 transition-colors">
            <X size={20} />
          </button>
        </div>

        <div className="p-5 space-y-4">
          <div>
            <label className="block text-xs font-semibold text-slate-600 mb-1.5 uppercase tracking-wide">
              Price per m²
            </label>
            <div className="flex">
              <span className="inline-flex items-center px-3 bg-slate-100 border border-r-0 border-slate-200 rounded-l-lg text-slate-500 text-sm font-medium">
                {currencySymbol}
              </span>
              <input
                type="number"
                min="0"
                step="0.01"
                value={pricePerSqm}
                onChange={(e) => setPricePerSqm(e.target.value)}
                className="flex-1 border border-slate-200 rounded-r-lg px-3 py-2.5 text-sm text-slate-700 focus:outline-none focus:ring-2 focus:ring-teal-400 focus:border-transparent"
                placeholder="3.50"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-600 mb-1.5 uppercase tracking-wide">
              Minimum Charge
            </label>
            <div className="flex">
              <span className="inline-flex items-center px-3 bg-slate-100 border border-r-0 border-slate-200 rounded-l-lg text-slate-500 text-sm font-medium">
                {currencySymbol}
              </span>
              <input
                type="number"
                min="0"
                step="0.01"
                value={minimumCharge}
                onChange={(e) => setMinimumCharge(e.target.value)}
                className="flex-1 border border-slate-200 rounded-r-lg px-3 py-2.5 text-sm text-slate-700 focus:outline-none focus:ring-2 focus:ring-teal-400 focus:border-transparent"
                placeholder="0.00"
              />
            </div>
            <p className="text-xs text-slate-400 mt-1">Leave as 0 for no minimum charge</p>
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-600 mb-1.5 uppercase tracking-wide">
              Currency Symbol
            </label>
            <input
              type="text"
              maxLength={3}
              value={currencySymbol}
              onChange={(e) => setCurrencySymbol(e.target.value)}
              className="w-24 border border-slate-200 rounded-lg px-3 py-2.5 text-sm text-slate-700 focus:outline-none focus:ring-2 focus:ring-teal-400 focus:border-transparent text-center"
            />
          </div>

          {error && (
            <p className="text-xs text-red-500 bg-red-50 rounded-lg px-3 py-2">{error}</p>
          )}
        </div>

        <div className="px-5 pb-5">
          <button
            onClick={handleSave}
            disabled={saving || saved}
            className={`w-full flex items-center justify-center gap-2 py-3 rounded-xl font-semibold text-sm transition-all
              ${saved
                ? 'bg-green-500 text-white'
                : saving
                  ? 'bg-teal-400 text-white cursor-not-allowed'
                  : 'bg-teal-600 hover:bg-teal-700 text-white'
              }`}
          >
            {saved ? (
              <><CheckCircle size={16} /> Saved!</>
            ) : saving ? (
              <><Loader2 size={16} className="animate-spin" /> Saving...</>
            ) : (
              <><Save size={16} /> Save Settings</>
            )}
          </button>
        </div>
      </div>
    </div>
  );
}
