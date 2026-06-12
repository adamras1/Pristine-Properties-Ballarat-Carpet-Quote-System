import { BedDouble, Sofa, DoorOpen, ArrowUp, Star } from 'lucide-react';
import { RoomCategory, CATEGORIES } from '../types';

interface NavigationProps {
  active: RoomCategory;
  onChange: (cat: RoomCategory) => void;
  roomCounts: Record<RoomCategory, number>;
}

const iconMap: Record<string, React.ReactNode> = {
  bed: <BedDouble size={18} />,
  sofa: <Sofa size={18} />,
  'door-open': <DoorOpen size={18} />,
  'arrow-up': <ArrowUp size={18} />,
  star: <Star size={18} />,
};

export default function Navigation({ active, onChange, roomCounts }: NavigationProps) {
  return (
    <nav className="flex border-b border-slate-200 bg-white">
      {CATEGORIES.map((cat) => {
        const isActive = active === cat.id;
        return (
          <button
            key={cat.id}
            onClick={() => onChange(cat.id)}
            className={`flex-1 flex flex-col items-center gap-1 py-3 px-2 text-xs font-medium transition-all relative
              ${isActive
                ? 'text-teal-600 border-b-2 border-teal-600 bg-teal-50'
                : 'text-slate-500 hover:text-slate-700 hover:bg-slate-50'
              }`}
          >
            {iconMap[cat.icon]}
            <span>{cat.label}</span>
            {roomCounts[cat.id] > 0 && (
              <span className={`absolute top-2 right-3 text-[10px] font-bold w-4 h-4 rounded-full flex items-center justify-center
                ${isActive ? 'bg-teal-600 text-white' : 'bg-slate-300 text-slate-700'}`}>
                {roomCounts[cat.id]}
              </span>
            )}
          </button>
        );
      })}
    </nav>
  );
}
