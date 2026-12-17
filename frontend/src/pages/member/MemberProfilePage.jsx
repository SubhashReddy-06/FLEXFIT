import { useEffect, useState } from 'react';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorState from '../../components/ErrorState';
import axiosClient from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';

export default function MemberProfilePage() {
  const [form, setForm] = useState({
    fullName: '', phoneNumber: '', age: '', gender: 'MALE', height: '', weight: '',
    fitnessGoal: 'GENERAL_FITNESS', activityLevel: 'MODERATELY_ACTIVE'
  });
  const [metrics, setMetrics] = useState({ bmi: null, bmiCategory: null, dailyCalorieTarget: null });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const { showToast } = useToast();

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await axiosClient.get('/members/profile');
      const d = res.data.data;
      setForm({
        fullName: d.fullName || '',
        phoneNumber: d.phoneNumber || '',
        age: d.age || '',
        gender: d.gender || 'MALE',
        height: d.height || '',
        weight: d.weight || '',
        fitnessGoal: d.fitnessGoal || 'GENERAL_FITNESS',
        activityLevel: d.activityLevel || 'MODERATELY_ACTIVE',
      });
      setMetrics({ bmi: d.bmi, bmiCategory: d.bmiCategory, dailyCalorieTarget: d.dailyCalorieTarget });
    } catch (err) {
      setError(err.message || 'Failed to load profile');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleSave = async (e) => {
    e.preventDefault();
    try {
      const res = await axiosClient.put('/members/profile', {
        ...form,
        age: form.age ? Number(form.age) : null,
        height: form.height ? Number(form.height) : null,
        weight: form.weight ? Number(form.weight) : null,
      });
      const d = res.data.data;
      setMetrics({ bmi: d.bmi, bmiCategory: d.bmiCategory, dailyCalorieTarget: d.dailyCalorieTarget });
      showToast('Profile updated & fitness metrics recalculated!');
    } catch (err) {
      showToast(err.message || 'Failed to update profile', 'error');
    }
  };

  return (
    <DashboardLayout title="My Profile">
      {loading ? <LoadingSpinner size="lg" /> : error ? <ErrorState message={error} onRetry={load} /> : (
        <div className="max-w-2xl space-y-6">
          <div className="bg-surface rounded-2xl border border-slate-200/80 p-5 flex flex-wrap gap-6">
            <div>
              <p className="text-xs text-muted">Calculated BMI</p>
              <p className="text-lg font-bold text-ink">{metrics.bmi ? `${metrics.bmi} (${metrics.bmiCategory})` : 'N/A'}</p>
            </div>
            <div>
              <p className="text-xs text-muted">Estimated Daily Calorie Target</p>
              <p className="text-lg font-bold text-accent">{metrics.dailyCalorieTarget ? `${metrics.dailyCalorieTarget} kcal` : 'N/A'}</p>
            </div>
          </div>

          <form onSubmit={handleSave} className="bg-surface rounded-2xl border border-slate-200/80 p-6 shadow-sm space-y-4">
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-ink mb-1">Full Name</label>
                <input value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl" />
              </div>
              <div>
                <label className="block text-sm font-medium text-ink mb-1">Phone</label>
                <input value={form.phoneNumber} onChange={(e) => setForm({ ...form, phoneNumber: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl" />
              </div>
              <div>
                <label className="block text-sm font-medium text-ink mb-1">Age</label>
                <input type="number" min={10} max={120} value={form.age} onChange={(e) => setForm({ ...form, age: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl" />
              </div>
              <div>
                <label className="block text-sm font-medium text-ink mb-1">Gender</label>
                <select value={form.gender} onChange={(e) => setForm({ ...form, gender: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl">
                  <option value="MALE">MALE</option>
                  <option value="FEMALE">FEMALE</option>
                  <option value="OTHER">OTHER</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-ink mb-1">Height (cm)</label>
                <input type="number" step="0.1" min={50} value={form.height} onChange={(e) => setForm({ ...form, height: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl" />
              </div>
              <div>
                <label className="block text-sm font-medium text-ink mb-1">Weight (kg)</label>
                <input type="number" step="0.1" min={20} value={form.weight} onChange={(e) => setForm({ ...form, weight: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl" />
              </div>
              <div>
                <label className="block text-sm font-medium text-ink mb-1">Fitness Goal</label>
                <select value={form.fitnessGoal} onChange={(e) => setForm({ ...form, fitnessGoal: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl">
                  <option value="WEIGHT_LOSS">WEIGHT_LOSS</option>
                  <option value="MUSCLE_GAIN">MUSCLE_GAIN</option>
                  <option value="ENDURANCE">ENDURANCE</option>
                  <option value="FLEXIBILITY">FLEXIBILITY</option>
                  <option value="GENERAL_FITNESS">GENERAL_FITNESS</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-ink mb-1">Activity Level</label>
                <select value={form.activityLevel} onChange={(e) => setForm({ ...form, activityLevel: e.target.value })} className="w-full px-3.5 py-2 text-sm border border-slate-200 rounded-xl">
                  <option value="SEDENTARY">SEDENTARY</option>
                  <option value="LIGHTLY_ACTIVE">LIGHTLY_ACTIVE</option>
                  <option value="MODERATELY_ACTIVE">MODERATELY_ACTIVE</option>
                  <option value="VERY_ACTIVE">VERY_ACTIVE</option>
                  <option value="EXTRA_ACTIVE">EXTRA_ACTIVE</option>
                </select>
              </div>
            </div>
            <button type="submit" className="px-5 py-2.5 bg-secondary text-white text-sm font-medium rounded-xl hover:bg-blue-700">
              Save & Recalculate
            </button>
          </form>
        </div>
      )}
    </DashboardLayout>
  );
}
