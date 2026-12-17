export default function ProgressBar({ value = 0, max = 100, label, color = 'bg-accent' }) {
  const pct = Math.min(100, Math.max(0, Math.round((value / (max || 100)) * 100)));
  return (
    <div className="w-full">
      {label && (
        <div className="flex justify-between text-xs font-medium text-muted mb-1.5">
          <span>{label}</span>
          <span className="text-ink">{pct}%</span>
        </div>
      )}
      <div className="w-full h-2.5 bg-slate-100 rounded-full overflow-hidden">
        <div
          className={`h-full ${color} rounded-full transition-all duration-500`}
          style={{ width: `${pct}%` }}
        />
      </div>
    </div>
  );
}
