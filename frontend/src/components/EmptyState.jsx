import { Inbox } from 'lucide-react';

export default function EmptyState({ title = 'No data available', description = 'Nothing to display yet.', action }) {
  return (
    <div className="flex flex-col items-center justify-center text-center py-12 px-4 bg-surface rounded-2xl border border-dashed border-slate-200">
      <div className="p-3 rounded-full bg-slate-100 text-muted mb-3">
        <Inbox className="w-6 h-6" />
      </div>
      <h4 className="text-sm font-semibold text-ink">{title}</h4>
      <p className="text-xs text-muted mt-1 max-w-xs">{description}</p>
      {action && <div className="mt-4">{action}</div>}
    </div>
  );
}
