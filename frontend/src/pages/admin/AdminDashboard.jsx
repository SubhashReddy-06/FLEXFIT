import { useEffect, useState } from 'react';
import { Users, UserCheck, CreditCard, DollarSign } from 'lucide-react';
import {
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
  Tooltip,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
} from 'recharts';
import DashboardLayout from '../../components/DashboardLayout';
import DashboardCard from '../../components/DashboardCard';
import ChartCard from '../../components/ChartCard';
import DataTable from '../../components/DataTable';
import StatusBadge from '../../components/StatusBadge';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorState from '../../components/ErrorState';
import axiosClient from '../../api/axiosClient';

const PIE_COLORS = ['#22C55E', '#EF4444'];

export default function AdminDashboard() {
  const [stats, setStats] = useState(null);
  const [members, setMembers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadData = async () => {
    setLoading(true);
    setError('');
    try {
      const [dashRes, membersRes] = await Promise.all([
        axiosClient.get('/admin/dashboard'),
        axiosClient.get('/admin/members?page=0&size=5'),
      ]);
      setStats(dashRes.data.data);
      setMembers(membersRes.data.data?.content || []);
    } catch (err) {
      setError(err.message || 'Failed to load admin dashboard');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  if (loading) {
    return (
      <DashboardLayout title="Admin Dashboard">
        <LoadingSpinner size="lg" />
      </DashboardLayout>
    );
  }

  if (error) {
    return (
      <DashboardLayout title="Admin Dashboard">
        <ErrorState message={error} onRetry={loadData} />
      </DashboardLayout>
    );
  }

  const membershipData = [
    { name: 'Active', value: stats?.activeMemberships || 0 },
    { name: 'Expired', value: stats?.expiredMemberships || 0 },
  ];

  const platformBarData = [
    { name: 'Members', count: stats?.totalMembers || 0 },
    { name: 'Trainers', count: stats?.totalTrainers || 0 },
    { name: 'Workouts', count: stats?.totalWorkoutPlans || 0 },
    { name: 'Today Check-ins', count: stats?.todayAttendanceCount || 0 },
  ];

  const columns = [
    { key: 'fullName', label: 'Name' },
    { key: 'email', label: 'Email' },
    { key: 'phoneNumber', label: 'Phone' },
    {
      key: 'active',
      label: 'Status',
      render: (row) => <StatusBadge status={row.active ? 'ACTIVE' : 'INACTIVE'} />,
    },
  ];

  return (
    <DashboardLayout title="Admin Dashboard">
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5 mb-6">
        <DashboardCard title="Total Members" value={stats?.totalMembers ?? 0} icon={Users} accent="blue" />
        <DashboardCard title="Total Trainers" value={stats?.totalTrainers ?? 0} icon={UserCheck} accent="navy" />
        <DashboardCard title="Active Memberships" value={stats?.activeMemberships ?? 0} icon={CreditCard} accent="green" />
        <DashboardCard
          title="Total Revenue"
          value={`$${Number(stats?.totalRevenue || 0).toFixed(2)}`}
          icon={DollarSign}
          accent="green"
        />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-6">
        <ChartCard title="Membership Distribution" subtitle="Active vs. Expired memberships">
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie data={membershipData} dataKey="value" nameKey="name" cx="50%" cy="50%" outerRadius={85} label>
                  {membershipData.map((_, idx) => (
                    <Cell key={idx} fill={PIE_COLORS[idx % PIE_COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </ChartCard>

        <ChartCard title="Platform Overview" subtitle="Live counts from MySQL">
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={platformBarData}>
                <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" />
                <XAxis dataKey="name" tick={{ fontSize: 12 }} />
                <YAxis allowDecimals={false} tick={{ fontSize: 12 }} />
                <Tooltip />
                <Bar dataKey="count" fill="#2563EB" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </ChartCard>
      </div>

      <div>
        <h3 className="text-base font-semibold text-ink mb-3">Recent Registered Members</h3>
        <DataTable columns={columns} data={members} emptyTitle="No members found" />
      </div>
    </DashboardLayout>
  );
}
