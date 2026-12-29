import { AlertCircle, CheckCircle2, Info, Loader2 } from 'lucide-react';

export function Title({ tag, title, sub, action }) {
  return (
    <div className="title-row">
      <div className="title">
        {tag && <small>{tag}</small>}
        <h1>{title}</h1>
        {sub && <p>{sub}</p>}
      </div>
      {action && <div className="title-action">{action}</div>}
    </div>
  );
}

export function Alert({ error, success, info, onDismiss }) {
  return (
    <>
      {error && (
        <div className="alert err" role="alert">
          <AlertCircle size={17} />
          <span>{error}</span>
          {onDismiss && (
            <button type="button" className="alert-close" onClick={onDismiss} aria-label="Dismiss">
              ×
            </button>
          )}
        </div>
      )}
      {success && (
        <div className="alert ok" role="status">
          <CheckCircle2 size={17} />
          <span>{success}</span>
          {onDismiss && (
            <button type="button" className="alert-close" onClick={onDismiss} aria-label="Dismiss">
              ×
            </button>
          )}
        </div>
      )}
      {info && (
        <div className="alert info" role="status">
          <Info size={17} />
          <span>{info}</span>
        </div>
      )}
    </>
  );
}

export function Empty({ icon = '🍽️', children = 'Nothing to show yet.', action }) {
  return (
    <div className="empty">
      <div className="empty-icon">{icon}</div>
      <p>{children}</p>
      {action && <div className="empty-action">{action}</div>}
    </div>
  );
}

const STATUS_VARIANTS = {
  APPROVED: 'ok',
  DELIVERED: 'ok',
  PAID: 'ok',
  COMPLETED: 'ok',
  AVAILABLE: 'ok',
  OPEN: 'ok',
  ACTIVE: 'ok',
  VERIFIED: 'ok',
  CONFIRMED: 'info',
  ACCEPTED: 'info',
  PREPARING: 'info',
  READY_FOR_PICKUP: 'warn',
  PICKED_UP: 'info',
  OUT_FOR_DELIVERY: 'info',
  ASSIGNED: 'warn',
  PENDING: 'warn',
  PLACED: 'warn',
  BUSY: 'warn',
  OFFLINE: 'muted',
  CLOSED: 'muted',
  INACTIVE: 'muted',
  UNAVAILABLE: 'muted',
  REJECTED: 'err',
  CANCELLED: 'err',
  FAILED: 'err',
};

export function Status({ value, label }) {
  const key = String(value || 'PENDING').toUpperCase();
  const variant = STATUS_VARIANTS[key] || 'warn';
  const text = label || key.replaceAll('_', ' ');
  return <span className={`status status-${variant}`}>{text}</span>;
}

export function Loading({ label = 'Loading…' }) {
  return (
    <div className="loading-box">
      <Loader2 size={20} className="spin" />
      <span>{label}</span>
    </div>
  );
}

export function Field({ label, hint, children }) {
  return (
    <label className="field">
      <span>{label}</span>
      {children}
      {hint && <em className="field-hint">{hint}</em>}
    </label>
  );
}
