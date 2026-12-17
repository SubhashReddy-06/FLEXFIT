import { useEffect, useState } from 'react';
import { Users, Dumbbell, Utensils, Star } from 'lucide-react';
import DashboardLayout from '../../components/DashboardLayout';
import DashboardCard from '../../components/DashboardCard';
import DataTable from '../../components/DataTable';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorState from '../../components/ErrorState';
import axiosClient from '../../api/axiosClient';

export default function TrainerDashboard() {
  const [dash, setDash] = useState(null);
  const [members, setMembers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const [dRes, mRes] = await Promise.all([
        axiosClient.get('/dashboard/trainer'),
        axiosClient.get('/trainers/assigned-members'),
      ]);
      setDash(dRes.data.data);
      setMembers(mRes.data.data || []);
    } catch (err) {
      setError(err.message || 'Failed to load trainer dashboard');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const columns = [
    { key: 'fullName', label: 'Member' },
    { key: 'email', label: 'Email' },
    { key: 'fitnessGoal', label: 'Goal' },
    { key: 'bmi', label: 'BMI', render: (r) => (r.bmi ? `${r.bmi} (${r.bmiCategory})` : 'N/A') },
    { key: 'dailyCalorieTarget', label: 'Calorie Target', render: (r) => (r.dailyCalorieTarget ? `${r.dailyCalorieTarget} kcal` : 'N/A') },
  ];

  return (
    <DashboardLayout title="Trainer Dashboard">
      {loading ? <LoadingSpinner size="lg" /> : error ? <ErrorState message={error} onRetry={load} /> : (
        <>
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5 mb-6">
            <DashboardCard title="Assigned Members" value={dash?.assignedMembersCount ?? 0} icon={Users} accent="blue" />
            <DashboardCard title="Workout Plans" value={dash?.totalWorkoutPlans ?? 0} icon={Dumbbell} accent="navy" />
            <DashboardCard title="Nutrition Plans" value={dash?.nutritionPlansCreated ?? 0} icon={Utensils} accent="green" />
            <DashboardCard title="Average Rating" value={`${dash?.averageRating ?? 0} / 5`} icon={Star} accent="green" />
          </div>

          <h3 className="text-base font-semibold text-ink mb-3">Assigned Members</h3>
          <DataTable columns={columns} data={members} emptyTitle="No assigned members yet" />
        </>
      )}
    </DashboardLayout>
  );
}
