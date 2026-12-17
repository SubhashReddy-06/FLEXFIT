import { AlertTriangle } from 'lucide-react';

export default function ErrorState({ message = 'Failed to load data.', onRetry }) {
  return (
    <div className="flex flex-col items-center justify-center text-center py-10 px-4 bg-red-50/50 rounded-2xl border border-red-200">
      <AlertTriangle className="w-7 h-7 text-red-500 mb-2" />
      <p className="text-sm font-medium text-red-800">{message}</p>
      {onRetry && (
        <button
          onClick={onRetry}
          className="mt-3 px-4 py-1.5 text-xs font-medium bg-white border border-red-200 text-red-700 rounded-lg hover:bg-red-50 transition-colors"
        >
          Try Again
        </button>
      )}
    </div>
  );
}
