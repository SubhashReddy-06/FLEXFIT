import { useEffect, useState } from 'react';
import { Plus } from 'lucide-react';
import { ResponsiveContainer, PieChart, Pie, Cell, Tooltip } from 'recharts';
import DashboardLayout from '../../components/DashboardLayout';
import ChartCard from '../../components/ChartCard';
import DataTable from '../../components/DataTable';
import Modal from '../../components/Modal';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorState from '../../components/ErrorState';
import axiosClient from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';

const MACRO_COLORS = ['#2563EB', '#22C55E', '#F59E0B'];

export default function MemberNutritionPage() {
  const [summary, setSummary] = useState(null);
  const [plans, setPlans] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [form, setForm] = useState({ mealName: '', calories: '', protein: '', carbohydrates: '', fats: '' });
  const { showToast } = useToast();

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const [sRes, pRes] = await Promise.all([
        axiosClient.get('/nutrition/summary'),
        axiosClient.get('/nutrition/plans/my'),
      ]);
      setSummary(sRes.data.data);
      setPlans(pRes.data.data || []);
    } catch (err) {
      setError(err.message || 'Failed to load nutrition data');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleLog = async (e) => {
    e.preventDefault();
    try {
      await axiosClient.post('/nutrition/logs', {
        mealName: form.mealName,
        calories: Number(form.calories),
        protein: Number(form.protein || 0),
        carbohydrates: Number(form.carbohydrates || 0),
        fats: Number(form.fats || 0),
      });
      showToast('Meal logged!');
      setModalOpen(false);
      setForm({ mealName: '', calories: '', protein: '', carbohydrates: '', fats: '' });
      load();
    } catch (err) {
      showToast(err.message || 'Failed to log meal', 'error');
    }
  };

  const macroData = [
    { name: 'Protein (g)', value: summary?.totalProteinConsumed || 0 },
    { name: 'Carbs (g)', value: summary?.totalCarbsConsumed || 0 },
    { name: 'Fats (g)', value: summary?.totalFatsConsumed || 0 },
  ];

  const logColumns = [
    { key: 'mealName', label: 'Meal' },
    { key: 'calories', label: 'Calories', render: (r) => `${r.calories} kcal` },
    { key: 'protein', label: 'Protein', render: (r) => `${r.protein}g` },
    { key: 'carbohydrates', label: 'Carbs', render: (r) => `${r.carbohydrates}g` },
    { key: 'fats', label: 'Fats', render: (r) => `${r.fats}g` },
  ];

  return (
    <DashboardLayout title="Nutrition & Calorie Tracking">
      <div className="flex justify-end mb-5">
        <button
          onClick={() => setModalOpen(true)}
          className="inline-flex items-center gap-2 px-4 py-2 bg-secondary text-white text-sm font-medium rounded-xl hover:bg-blue-700"
        >
          <Plus className="w-4 h-4" /> Log Meal
        </button>
      </div>

      {loading ? <LoadingSpinner size="lg" /> : error ? <ErrorState message={error} onRetry={load} /> : (
        <div className="space-y-6">
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <ChartCard title="Today's Macronutrient Breakdown" subtitle={`Total: ${summary?.totalCaloriesConsumed || 0} kcal`}>
              <div className="h-60">
                <ResponsiveContainer width="100%" height="100%">
                  <PieChart>
                    <Pie data={macroData} dataKey="value" nameKey="name" cx="50%" cy="50%" outerRadius={80} label>
                      {macroData.map((_, idx) => (
                        <Cell key={idx} fill={MACRO_COLORS[idx % MACRO_COLORS.length]} />
                      ))}
                    </Pie>
                    <Tooltip />
                  </PieChart>
                </ResponsiveContainer>
              </div>
            </ChartCard>

            <ChartCard title="Assigned Nutrition Plans" subtitle="Personalized trainer targets">
              {plans.length === 0 ? (
                <p className="text-sm text-muted py-8 text-center">No nutrition plans assigned yet.</p>
              ) : (
                <div className="space-y-3">
                  {plans.map((p) => (
                    <div key={p.id} className="p-4 rounded-xl border border-slate-200 bg-slate-50/50">
                      <div className="flex justify-between items-center">
                        <h4 className="font-semibold text-ink">{p.title}</h4>
                        <span className="text-xs font-semibold text-secondary">{p.dailyCalories} kcal/day</span>
                      </div>
                      <p className="text-xs text-muted mt-1">{p.description}</p>
                      <div className="flex gap-4 mt-2 text-xs text-ink">
                        <span>P: {p.protein}g</span>
                        <span>C: {p.carbohydrates}g</span>
                        <span>F: {p.fats}g</span>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </ChartCard>
          </div>

          <div>
            <h3 className="text-base font-semibold text-ink mb-3">Today's Meal Logs</h3>
            <DataTable columns={logColumns} data={summary?.logs || []} emptyTitle="No meals logged today" />
          </div>
        </div>
      )}

      <Modal isOpen={modalOpen} onClose={() => setModalOpen(false)} title="Log Daily Meal">
        <form onSubmit={handleLog} className="space-y-4">
          <input required placeholder="Meal Name (e.g., Lunch)" value={form.mealName} onChange={(e) => setForm({ ...form, mealName: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl" />
          <div className="grid grid-cols-2 gap-3">
            <input type="number" required min={0} placeholder="Calories (kcal)" value={form.calories} onChange={(e) => setForm({ ...form, calories: e.target.value })} className="px-3 py-2 text-sm border border-slate-200 rounded-xl" />
            <input type="number" min={0} placeholder="Protein (g)" value={form.protein} onChange={(e) => setForm({ ...form, protein: e.target.value })} className="px-3 py-2 text-sm border border-slate-200 rounded-xl" />
            <input type="number" min={0} placeholder="Carbs (g)" value={form.carbohydrates} onChange={(e) => setForm({ ...form, carbohydrates: e.target.value })} className="px-3 py-2 text-sm border border-slate-200 rounded-xl" />
            <input type="number" min={0} placeholder="Fats (g)" value={form.fats} onChange={(e) => setForm({ ...form, fats: e.target.value })} className="px-3 py-2 text-sm border border-slate-200 rounded-xl" />
          </div>
          <div className="flex justify-end gap-2">
            <button type="button" onClick={() => setModalOpen(false)} className="px-4 py-2 text-sm text-muted">Cancel</button>
            <button type="submit" className="px-4 py-2 text-sm font-medium bg-secondary text-white rounded-xl">Save Log</button>
          </div>
        </form>
      </Modal>
    </DashboardLayout>
  );
}
