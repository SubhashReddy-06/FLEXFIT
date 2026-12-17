export default function DashboardCard({ title, value, subtitle, icon: Icon, accent = 'blue' }) {
  const iconBg =
    accent === 'green'
      ? 'bg-green-50 text-accent'
      : accent === 'navy'
      ? 'bg-indigo-50 text-primary'
      : 'bg-blue-50 text-secondary';

  return (
    <div className="animate-fade-in bg-surface rounded-2xl border border-slate-200/80 p-5 shadow-sm hover:shadow-md transition-shadow">
      <div className="flex items-start justify-between gap-4">
        <div>
          <p className="text-sm font-medium text-muted">{title}</p>
          <p className="mt-2 text-2xl font-bold text-ink tracking-tight">{value}</p>
          {subtitle && <p className="mt-1 text-xs text-muted">{subtitle}</p>}
        </div>
        {Icon && (
          <div className={`p-3 rounded-xl ${iconBg}`}>
            <Icon className="w-5 h-5" />
          </div>
        )}
      </div>
    </div>
  );
}
