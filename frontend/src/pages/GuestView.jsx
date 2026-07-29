import { useEffect, useState } from 'react';
import { api } from '../api/client';

function toDateTimeLocalValue(date) {
  const pad = (n) => String(n).padStart(2, '0');
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`;
}

function defaultArrival() {
  const d = new Date();
  d.setMinutes(0, 0, 0);
  d.setHours(d.getHours() + 1);
  return toDateTimeLocalValue(d);
}

function defaultDeparture() {
  const d = new Date();
  d.setMinutes(0, 0, 0);
  d.setHours(d.getHours() + 3);
  return toDateTimeLocalValue(d);
}

function GuestView() {
  const [lots, setLots] = useState([]);
  const [slots, setSlots] = useState([]);
  const [selectedLotId, setSelectedLotId] = useState('');
  const [form, setForm] = useState({
    parkingSlotId: '',
    driverName: '',
    phoneNumber: '',
    vehicleNumber: '',
    originLocation: '',
    expectedArrival: defaultArrival(),
    expectedDeparture: defaultDeparture(),
    remarks: '',
  });
  const [availability, setAvailability] = useState(null);
  const [createdBooking, setCreatedBooking] = useState(null);
  const [lookupRef, setLookupRef] = useState('');
  const [lookedUpBooking, setLookedUpBooking] = useState(null);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    async function load() {
      try {
        const lotData = await api.getLots();
        setLots(lotData);
        if (lotData.length > 0) {
          setSelectedLotId(String(lotData[0].id));
        }
      } catch (err) {
        setError(err.message);
      }
    }
    load();
  }, []);

  useEffect(() => {
    async function loadSlots() {
      if (!selectedLotId) {
        setSlots([]);
        return;
      }
      try {
        const slotData = await api.getSlots(selectedLotId);
        setSlots(slotData);
        setForm((prev) => ({
          ...prev,
          parkingSlotId: slotData[0] ? String(slotData[0].id) : '',
        }));
      } catch (err) {
        setError(err.message);
      }
    }
    loadSlots();
  }, [selectedLotId]);

  const selectedLot = lots.find((lot) => String(lot.id) === String(selectedLotId));

  function updateField(field, value) {
    setForm((prev) => ({ ...prev, [field]: value }));
    setAvailability(null);
    setCreatedBooking(null);
  }

  async function handleCheckAvailability(event) {
    event.preventDefault();
    setError('');
    setMessage('');
    setLoading(true);
    try {
      const result = await api.checkAvailability({
        parkingSlotId: Number(form.parkingSlotId),
        expectedArrival: form.expectedArrival,
        expectedDeparture: form.expectedDeparture,
      });
      setAvailability(result);
      setMessage(result.message);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleSubmitBooking(event) {
    event.preventDefault();
    setError('');
    setMessage('');
    setLoading(true);
    try {
      const booking = await api.createBooking({
        parkingSlotId: Number(form.parkingSlotId),
        driverName: form.driverName,
        phoneNumber: form.phoneNumber,
        vehicleNumber: form.vehicleNumber,
        originLocation: form.originLocation || null,
        expectedArrival: form.expectedArrival,
        expectedDeparture: form.expectedDeparture,
        remarks: form.remarks || null,
      });
      setCreatedBooking(booking);
      setMessage(`Booking submitted. Reference: ${booking.bookingReferenceNumber}`);
      setAvailability(null);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleLookup(event) {
    event.preventDefault();
    setError('');
    setMessage('');
    setLoading(true);
    try {
      const booking = await api.getBookingByReference(lookupRef.trim());
      setLookedUpBooking(booking);
    } catch (err) {
      setLookedUpBooking(null);
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="panel-grid">
      <section className="panel">
        <h2>Parking details</h2>
        {selectedLot ? (
          <div className="detail-block">
            <p><strong>{selectedLot.name}</strong></p>
            <p>{selectedLot.address}</p>
            <p>{selectedLot.description}</p>
            <p>Hourly rate: ₹{selectedLot.hourlyRate}</p>
            <p>Total slots: {selectedLot.totalSlots}</p>
          </div>
        ) : (
          <p>No parking lots available.</p>
        )}

        <label>
          Parking lot
          <select
            value={selectedLotId}
            onChange={(e) => setSelectedLotId(e.target.value)}
          >
            {lots.map((lot) => (
              <option key={lot.id} value={lot.id}>
                {lot.name} ({lot.lotCode})
              </option>
            ))}
          </select>
        </label>
      </section>

      <section className="panel">
        <h2>Request a booking</h2>
        <form className="form" onSubmit={handleSubmitBooking}>
          <label>
            Slot
            <select
              required
              value={form.parkingSlotId}
              onChange={(e) => updateField('parkingSlotId', e.target.value)}
            >
              {slots.map((slot) => (
                <option key={slot.id} value={slot.id}>
                  {slot.slotName} ({slot.slotCode}) — {slot.slotType}
                </option>
              ))}
            </select>
          </label>

          <div className="form-row">
            <label>
              Expected arrival
              <input
                type="datetime-local"
                required
                value={form.expectedArrival}
                onChange={(e) => updateField('expectedArrival', e.target.value)}
              />
            </label>
            <label>
              Expected departure
              <input
                type="datetime-local"
                required
                value={form.expectedDeparture}
                onChange={(e) => updateField('expectedDeparture', e.target.value)}
              />
            </label>
          </div>

          <div className="form-actions">
            <button type="button" onClick={handleCheckAvailability} disabled={loading || !form.parkingSlotId}>
              Check availability
            </button>
          </div>

          {availability && (
            <div className={`notice ${availability.available ? 'success' : 'warning'}`}>
              <p>{availability.message}</p>
              <p>Estimated charge: ₹{availability.estimatedCharge}</p>
            </div>
          )}

          <label>
            Driver name
            <input
              required
              value={form.driverName}
              onChange={(e) => updateField('driverName', e.target.value)}
            />
          </label>
          <label>
            Phone number
            <input
              required
              value={form.phoneNumber}
              onChange={(e) => updateField('phoneNumber', e.target.value)}
            />
          </label>
          <label>
            Vehicle number
            <input
              required
              value={form.vehicleNumber}
              onChange={(e) => updateField('vehicleNumber', e.target.value)}
            />
          </label>
          <label>
            Origin location
            <input
              value={form.originLocation}
              onChange={(e) => updateField('originLocation', e.target.value)}
            />
          </label>
          <label>
            Remarks
            <textarea
              rows="2"
              value={form.remarks}
              onChange={(e) => updateField('remarks', e.target.value)}
            />
          </label>

          <button type="submit" disabled={loading || !form.parkingSlotId}>
            Submit booking request
          </button>
        </form>

        {createdBooking && (
          <div className="notice success">
            <p>Reference: <strong>{createdBooking.bookingReferenceNumber}</strong></p>
            <p>Status: {createdBooking.status}</p>
            <p>Estimated charge: ₹{createdBooking.estimatedCharge}</p>
          </div>
        )}
      </section>

      <section className="panel">
        <h2>Look up booking</h2>
        <form className="form" onSubmit={handleLookup}>
          <label>
            Booking reference number
            <input
              required
              value={lookupRef}
              onChange={(e) => setLookupRef(e.target.value)}
              placeholder="HH-20260728-1234"
            />
          </label>
          <button type="submit" disabled={loading}>Find booking</button>
        </form>

        {lookedUpBooking && (
          <div className="detail-block">
            <p><strong>{lookedUpBooking.bookingReferenceNumber}</strong></p>
            <p>Status: {lookedUpBooking.status}</p>
            <p>Driver: {lookedUpBooking.driverName}</p>
            <p>Vehicle: {lookedUpBooking.vehicleNumber}</p>
            <p>Slot: {lookedUpBooking.slotName} ({lookedUpBooking.slotCode})</p>
            <p>Arrival: {lookedUpBooking.expectedArrival}</p>
            <p>Departure: {lookedUpBooking.expectedDeparture}</p>
            <p>Estimated charge: ₹{lookedUpBooking.estimatedCharge}</p>
          </div>
        )}
      </section>

      {(error || message) && (
        <div className="status-bar">
          {error && <p className="error-text">{error}</p>}
          {!error && message && <p className="success-text">{message}</p>}
        </div>
      )}
    </div>
  );
}

export default GuestView;
