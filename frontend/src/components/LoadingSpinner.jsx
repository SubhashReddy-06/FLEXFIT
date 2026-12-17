export default function LoadingSpinner({ size = 'md' }) {
  const cls = size === 'lg' ? 'w-10 h-10 border-4' : size === 'sm' ? 'w-4 h-4 border-2' : 'w-6 h-6 border-2';
  return (
    <div className="flex items-center justify-center p-4">
      <div className={`${cls} border-slate-200 border-t-secondary rounded-full animate-spin`} />
    </div>
  );
}
