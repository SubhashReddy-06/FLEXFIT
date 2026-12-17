export default function ChartCard({ title, subtitle, action, children }) {
  return (
    <div className="animate-fade-in bg-surface rounded-2xl border border-slate-200/80 p-5 shadow-sm">
      <div className="flex items-center justify-between gap-4 mb-4">
        <div>
          <h3 className="text-base font-semibold text-ink">{title}</h3>
          {subtitle && <p className="text-xs text-muted mt-0.5">{subtitle}</p>}
        </div>
        {action}
      </div>
      <div className="w-full">{children}</div>
    </div>
  );
}
