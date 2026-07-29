const API_BASE = '/api';

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {}),
    },
    ...options,
  });

  const text = await response.text();
  const data = text ? JSON.parse(text) : null;

  if (!response.ok) {
    const message = data?.message || `Request failed (${response.status})`;
    throw new Error(message);
  }

  return data;
}

export const api = {
  health: () => request('/health'),
  getLots: () => request('/parking/lots'),
  getSlots: (parkingLotId) => {
    const query = parkingLotId ? `?parkingLotId=${parkingLotId}` : '';
    return request(`/parking/slots${query}`);
  },
  checkAvailability: (payload) =>
    request('/parking/availability', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  createBooking: (payload) =>
    request('/bookings', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  getBookingByReference: (reference) =>
    request(`/bookings/reference/${encodeURIComponent(reference)}`),
  listBookings: (status) => {
    const query = status ? `?status=${status}` : '';
    return request(`/bookings${query}`);
  },
  approveBooking: (id, remarks) =>
    request(`/bookings/${id}/approve`, {
      method: 'POST',
      body: JSON.stringify({ remarks }),
    }),
  rejectBooking: (id, remarks) =>
    request(`/bookings/${id}/reject`, {
      method: 'POST',
      body: JSON.stringify({ remarks }),
    }),
  markArrived: (id, remarks) =>
    request(`/bookings/${id}/arrive`, {
      method: 'POST',
      body: JSON.stringify({ remarks }),
    }),
  markCompleted: (id, remarks) =>
    request(`/bookings/${id}/complete`, {
      method: 'POST',
      body: JSON.stringify({ remarks }),
    }),
  cancelBooking: (id, remarks) =>
    request(`/bookings/${id}/cancel`, {
      method: 'POST',
      body: JSON.stringify({ remarks }),
    }),
};
