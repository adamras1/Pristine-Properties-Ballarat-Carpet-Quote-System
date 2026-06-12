import { Plus, Info } from 'lucide-react';
import { Room, CategoryConfig } from '../types';
import RoomCard from './RoomCard';

interface RoomListProps {
  category: CategoryConfig;
  rooms: Room[];
  pricePerSqm: number;
  currencySymbol: string;
  onAdd: () => void;
  onRemove: (id: string) => void;
  onChange: (id: string, field: keyof Room, value: string) => void;
}

export default function RoomList({
  category,
  rooms,
  pricePerSqm,
  currencySymbol,
  onAdd,
  onRemove,
  onChange,
}: RoomListProps) {
  return (
    <div className="flex-1 overflow-y-auto">
      {category.hint && (
        <div className="mx-4 mt-4 flex items-start gap-2 bg-blue-50 border border-blue-100 rounded-lg px-3 py-2.5">
          <Info size={14} className="text-blue-400 flex-shrink-0 mt-0.5" />
          <p className="text-xs text-blue-600">{category.hint}</p>
        </div>
      )}

      <div className="p-4 space-y-3">
        {rooms.map((room, index) => (
          <RoomCard
            key={room.id}
            room={room}
            index={index}
            pricePerSqm={pricePerSqm}
            currencySymbol={currencySymbol}
            onChange={onChange}
            onRemove={onRemove}
            canRemove={rooms.length > 1}
          />
        ))}
      </div>

      <div className="px-4 pb-4">
        <button
          onClick={onAdd}
          className="w-full flex items-center justify-center gap-2 border-2 border-dashed border-teal-300 text-teal-600 rounded-xl py-3 text-sm font-medium hover:border-teal-400 hover:bg-teal-50 transition-all"
        >
          <Plus size={16} />
          Add {category.defaultRoomName}
        </button>
      </div>
    </div>
  );
}
