import { useEffect, useState } from 'react';
import { Plus } from 'lucide-react';
import { ResponsiveContainer, LineChart, Line, XAxis, YAxis, Tooltip, CartesianGrid } from 'recharts';
import DashboardLayout from '../../components/DashboardLayout';
import DashboardCard from '../../components/DashboardCard';
import ChartCard from '../../components/ChartCard';
import DataTable from '../../components/DataTable';
import Modal from '../../components/Modal';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorState from '../../components/ErrorState';
import axiosClient from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';

export default function MemberProgressPage() {
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [form, setForm] = useState({ weight: '', notes: '' });
  const { showToast } = useToast();

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await axiosClient.get('/progress/my');
      setSummary(res.data.data);
    } catch (err) {
      setError(err.message || 'Failed to load progress');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleRecord = async (e) => {
    e.preventDefault();
    try {
      await axiosClient.post('/progress', { weight: Number(form.weight), notes: form.notes });
      showToast('Progress recorded!');
      setModalOpen(false);
      setForm({ weight: '', notes: '' });
      load();
    } catch (err) {
      showToast(err.message || 'Failed to record progress', 'error');
    }
  };

  const chartData = (summary?.history || []).slice().reverse();
  const columns = [
    { key: 'recordedDate', label: 'Date' },
    { key: 'weight', label: 'Weight (kg)' },
    { key: 'bmi', label: 'BMI', render: (r) => r.bmi ?? 'N/A' },
    { key: 'notes', label: 'Notes' },
  ];

  return (
    <DashboardLayout title="Progress Tracking">
      <div className="flex justify-end mb-5">
        <button
          onClick={() => setModalOpen(true)}
          className="inline-flex items-center gap-2 px-4 py-2 bg-secondary text-white text-sm font-medium rounded-xl hover:bg-blue-700"
        >
          <Plus className="w-4 h-4" /> Record Weight
        </button>
      </div>

      {loading ? <LoadingSpinner size="lg" /> : error ? <ErrorState message={error} onRetry={load} /> : (
        <div className="space-y-6">
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-5">
            <DashboardCard title="Starting Weight" value={summary?.startingWeight ? `${summary.startingWeight} kg` : 'N/A'} accent="navy" />
            <DashboardCard title="Current Weight" value={summary?.currentWeight ? `${summary.currentWeight} kg` : 'N/A'} accent="blue" />
            <DashboardCard
              title="Weight Change"
              value={summary?.weightChange != null ? `${summary.weightChange > 0 ? '+' : ''}${summary.weightChange} kg` : 'N/A'}
              accent="green"
            />
          </div>

          <ChartCard title="Weight Trend" subtitle="Chronological weight progression">
            <div className="h-64">
              <ResponsiveContainer width="100%" height="100%">
                <LineChart data={chartData}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" />
                  <XAxis dataKey="recordedDate" tick={{ fontSize: 12 }} />
                  <YAxis domain={['auto', 'auto']} tick={{ fontSize: 12 }} />
                  <Tooltip />
                  <Line type="monotone" dataKey="weight" stroke="#22C55E" strokeWidth={2.5} dot={{ r: 4 }} />
                </LineChart>
              </ResponsiveContainer>
            </div>
          </ChartCard>

          <DataTable columns={columns} data={summary?.history || []} emptyTitle="No progress records yet" />
        </div>
      )}

      <Modal isOpen={modalOpen} onClose={() => setModalOpen(false)} title="Record Weight Progress">
        <form onSubmit={handleRecord} className="space-y-4">
          <input type="number" step="0.1" min={20} required placeholder="Weight (kg)" value={form.weight} onChange={(e) => setForm({ ...form, weight: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl" />
          <textarea placeholder="Notes (optional)" value={form.notes} onChange={(e) => setForm({ ...form, notes: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl" />
          <div className="flex justify-end gap-2">
            <button type="button" onClick={() => setModalOpen(false)} className="px-4 py-2 text-sm text-muted">Cancel</button>
            <button type="submit" className="px-4 py-2 text-sm font-medium bg-secondary text-white rounded-xl">Save</button>
          </div>
        </form>
      </Modal>
    </DashboardLayout>
  );
}
