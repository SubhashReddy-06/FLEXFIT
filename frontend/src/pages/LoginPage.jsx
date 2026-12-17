import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Eye, EyeOff, Lock, Mail, Shield, ArrowRight } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

export default function LoginPage() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [rememberMe, setRememberMe] = useState(true);
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const { login } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    if (!email.trim() || !password) {
      setError('Please enter both email and password.');
      return;
    }

    setSubmitting(true);
    try {
      const user = await login(email.trim(), password, rememberMe);
      showToast(`Welcome back, ${user.fullName}!`);
      if (user.role === 'ADMIN') navigate('/admin');
      else if (user.role === 'TRAINER') navigate('/trainer');
      else navigate('/member');
    } catch (err) {
      setError(err.message || 'Invalid email or password.');
    } finally {
      setSubmitting(false);
    }
  };

  const fillDemo = (demoEmail) => {
    setEmail(demoEmail);
    setPassword('FlexFit@2026');
    setError('');
  };

  return (
    <div className="min-h-screen flex bg-background">
      {/* Left Branding Panel */}
      <div className="hidden lg:flex lg:w-1/2 bg-primary text-white p-12 flex-col justify-between relative overflow-hidden">
        <div className="relative z-10 flex items-center gap-3">
          <div className="p-2.5 rounded-xl bg-accent/20 text-accent">
            <Shield className="w-7 h-7" />
          </div>
          <span className="text-2xl font-bold tracking-tight">
            Flex<span className="text-accent">Fit</span>
          </span>
        </div>

        <div className="relative z-10 max-w-md">
          <h2 className="text-4xl font-bold leading-tight">
            Intelligent Fitness Management, Built for Scale.
          </h2>
          <p className="mt-4 text-slate-300 text-base leading-relaxed">
            Unified workspace for gym administrators, certified trainers, and members. Track workouts, nutrition, BMI, attendance, and memberships in real time.
          </p>
        </div>

        <div className="relative z-10 text-sm text-slate-400">
          FlexFit Platform &bull; Spring Boot 3 + React
        </div>
      </div>

      {/* Right Login Form */}
      <div className="flex-1 flex items-center justify-center p-6 sm:p-12">
        <div className="w-full max-w-md bg-surface rounded-2xl border border-slate-200/80 shadow-sm p-8 animate-fade-in">
          <div className="lg:hidden flex items-center gap-2.5 mb-6">
            <div className="p-2 rounded-xl bg-primary text-accent">
              <Shield className="w-5 h-5" />
            </div>
            <span className="text-xl font-bold text-primary">
              Flex<span className="text-accent">Fit</span>
            </span>
          </div>

          <h1 className="text-2xl font-bold text-ink">Sign in to your account</h1>
          <p className="text-sm text-muted mt-1">Enter your credentials to access your dashboard.</p>

          {error && (
            <div className="mt-4 p-3 rounded-xl bg-red-50 border border-red-200 text-xs font-medium text-red-700">
              {error}
            </div>
          )}

          <form onSubmit={handleSubmit} className="mt-6 space-y-4">
            <div>
              <label className="block text-sm font-medium text-ink mb-1.5">Email address</label>
              <div className="relative">
                <Mail className="w-4 h-4 text-muted absolute left-3.5 top-1/2 -translate-y-1/2" />
                <input
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="you@flexfit.com"
                  className="w-full pl-10 pr-4 py-2.5 text-sm border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-secondary/20 focus:border-secondary"
                />
              </div>
            </div>

            <div>
              <label className="block text-sm font-medium text-ink mb-1.5">Password</label>
              <div className="relative">
                <Lock className="w-4 h-4 text-muted absolute left-3.5 top-1/2 -translate-y-1/2" />
                <input
                  type={showPassword ? 'text' : 'password'}
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  placeholder="••••••••"
                  className="w-full pl-10 pr-10 py-2.5 text-sm border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-secondary/20 focus:border-secondary"
                />
                <button
                  type="button"
                  onClick={() => setShowPassword(!showPassword)}
                  className="absolute right-3 top-1/2 -translate-y-1/2 text-muted hover:text-ink"
                >
                  {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                </button>
              </div>
            </div>

            <div className="flex items-center justify-between">
              <label className="flex items-center gap-2 text-sm text-muted cursor-pointer">
                <input
                  type="checkbox"
                  checked={rememberMe}
                  onChange={(e) => setRememberMe(e.target.checked)}
                  className="rounded border-slate-300 text-secondary focus:ring-secondary"
                />
                Remember me
              </label>
            </div>

            <button
              type="submit"
              disabled={submitting}
              className="w-full flex items-center justify-center gap-2 py-2.5 px-4 bg-secondary hover:bg-blue-700 text-white font-semibold rounded-xl shadow-sm transition-all disabled:opacity-60"
            >
              {submitting ? 'Signing in...' : 'Sign In'}
              {!submitting && <ArrowRight className="w-4 h-4" />}
            </button>
          </form>

          <div className="mt-6 pt-5 border-t border-slate-100">
            <p className="text-xs font-medium text-muted mb-2.5">Quick Demo Accounts (Password: FlexFit@2026)</p>
            <div className="grid grid-cols-3 gap-2">
              <button
                type="button"
                onClick={() => fillDemo('admin@flexfit.com')}
                className="px-2.5 py-1.5 text-xs font-medium rounded-lg border border-slate-200 hover:bg-slate-50 text-ink transition-colors"
              >
                Admin
              </button>
              <button
                type="button"
                onClick={() => fillDemo('trainer@flexfit.com')}
                className="px-2.5 py-1.5 text-xs font-medium rounded-lg border border-slate-200 hover:bg-slate-50 text-ink transition-colors"
              >
                Trainer
              </button>
              <button
                type="button"
                onClick={() => fillDemo('member@flexfit.com')}
                className="px-2.5 py-1.5 text-xs font-medium rounded-lg border border-slate-200 hover:bg-slate-50 text-ink transition-colors"
              >
                Member
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
