import { useCallback, useEffect, useState } from 'react';
import { api } from '../api/client';

const STATUS_FILTERS = ['ALL', 'PENDING', 'APPROVED', 'ARRIVED', 'COMPLETED', 'REJECTED', 'CANCELLED'];

function OperatorView() {
  const [bookings, setBookings] = useState([]);
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  const [loading, setLoading] = useState(false);

  const loadBookings = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const data = await api.listBookings(statusFilter === 'ALL' ? null : statusFilter);
      setBookings(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, [statusFilter]);

  useEffect(() => {
    loadBookings();
  }, [loadBookings]);

  async function runAction(action, bookingId, successText) {
    setError('');
    setMessage('');
    setLoading(true);
    try {
      await action(bookingId);
      setMessage(successText);
      await loadBookings();
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  function actionsFor(booking) {
    const id = booking.id;
    switch (booking.status) {
      case 'PENDING':
        return (
          <>
            <button type="button" onClick={() => runAction(api.approveBooking, id, 'Booking approved')}>
              Approve
            </button>
            <button type="button" className="danger" onClick={() => runAction(api.rejectBooking, id, 'Booking rejected')}>
              Reject
            </button>
            <button type="button" className="secondary" onClick={() => runAction(api.cancelBooking, id, 'Booking cancelled')}>
              Cancel
            </button>
          </>
        );
      case 'APPROVED':
        return (
          <>
            <button type="button" onClick={() => runAction(api.markArrived, id, 'Marked as arrived')}>
              Mark arrived
            </button>
            <button type="button" className="secondary" onClick={() => runAction(api.cancelBooking, id, 'Booking cancelled')}>
              Cancel
            </button>
          </>
        );
      case 'ARRIVED':
        return (
          <button type="button" onClick={() => runAction(api.markCompleted, id, 'Marked as completed')}>
            Mark completed
          </button>
        );
      default:
        return <span className="muted">No actions</span>;
    }
  }

  return (
    <div className="panel">
      <div className="panel-header">
        <h2>Operator bookings</h2>
        <div className="toolbar">
          <label>
            Status
            <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
              {STATUS_FILTERS.map((status) => (
                <option key={status} value={status}>{status}</option>
              ))}
            </select>
          </label>
          <button type="button" onClick={loadBookings} disabled={loading}>
            Refresh
          </button>
        </div>
      </div>

      {(error || message) && (
        <div className="status-bar">
          {error && <p className="error-text">{error}</p>}
          {!error && message && <p className="success-text">{message}</p>}
        </div>
      )}

      {bookings.length === 0 ? (
        <p className="muted">No bookings found.</p>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Reference</th>
                <th>Driver</th>
                <th>Vehicle</th>
                <th>Slot</th>
                <th>Arrival</th>
                <th>Departure</th>
                <th>Charge</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {bookings.map((booking) => (
                <tr key={booking.id}>
                  <td>{booking.bookingReferenceNumber}</td>
                  <td>
                    <div>{booking.driverName}</div>
                    <div className="muted">{booking.phoneNumber}</div>
                  </td>
                  <td>{booking.vehicleNumber}</td>
                  <td>{booking.slotCode}</td>
                  <td>{booking.expectedArrival?.replace('T', ' ')}</td>
                  <td>{booking.expectedDeparture?.replace('T', ' ')}</td>
                  <td>₹{booking.estimatedCharge}</td>
                  <td><span className={`badge status-${booking.status}`}>{booking.status}</span></td>
                  <td className="actions-cell">{actionsFor(booking)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

export default OperatorView;
