import { useState, useEffect, useCallback } from "react";
import { api } from "./api";
import PageHeading from "./PageHeading";

function RoomCard({ room, rooms, run }) {
  const [cap, setCap] = useState(room.capacity);
  const free = room.capacity - room.occupied;
  const targets = rooms.filter((r) => r.id !== room.id && r.available && r.occupied < r.capacity);

  const save = () => run(() => api(`/rooms/${room.id}`, "PATCH", { capacity: cap }));
  const setAvailability = (available) => run(() => api(`/rooms/${room.id}`, "PATCH", { available }));
  const remove = () =>
    window.confirm(`Delete Room ${room.room_no}?`) && run(() => api(`/rooms/${room.id}`, "DELETE"));
  const move = (tenantId, roomId) =>
    roomId && run(() => api("/rooms/move", "PATCH", { tenant_id: tenantId, room_id: Number(roomId) }));
  const removeTenant = (t) =>
    window.confirm(`Delete ${t.full_name} and permanently remove their maintenance/visitor requests, all bills (including unpaid), and receipt images?`) &&
    run(() => api(`/tenants/${t.id}`, "DELETE"));

  return (
    <div className="card room">
      <div className="card-head">
        <h3>Room {room.room_no}</h3>
        <span className={"badge " + (room.available && free > 0 ? "approved" : "rejected")}>
          {!room.available ? "Unavailable" : free > 0 ? `${free} slot${free > 1 ? "s" : ""} left` : "Full"}
        </span>
      </div>
      <div className="occ">
        <div className="bar"><div style={{ width: Math.min(100, (room.occupied / room.capacity) * 100) + "%" }} /></div>
        <b>{room.occupied}/{room.capacity}</b>
      </div>

      <ul className="list">
        {room.tenants.length === 0 && <li><small>No tenants yet</small></li>}
        {room.tenants.map((t) => (
          <li key={t.id}>
            <div className="info">
              <strong>{t.full_name}</strong>
              <small>{t.contact || "no contact"} · @{t.username}</small>
            </div>
            <div className="actions">
              <select value="" onChange={(e) => move(t.id, e.target.value)}>
                <option value="">Move to...</option>
                {targets.map((r) => <option key={r.id} value={r.id}>Room {r.room_no} ({r.occupied}/{r.capacity})</option>)}
              </select>
              <button className="btn no" onClick={() => removeTenant(t)}>Remove</button>
            </div>
          </li>
        ))}
      </ul>

      <label className="room-availability">
        <input type="checkbox" checked={room.available} onChange={(e) => setAvailability(e.target.checked)} />
        Accepting tenant registrations
      </label>

      <div className="room-actions">
        <label>Max tenants
          <input type="number" min="1" max="20" value={cap} onChange={(e) => setCap(e.target.value)} />
        </label>
        <button className="btn pri" onClick={save}>Save</button>
        <button className="btn no" onClick={remove}>Delete room</button>
      </div>
    </div>
  );
}

export default function Rooms() {
  const [rooms, setRooms] = useState([]);
  const [msg, setMsg] = useState("");
  const [f, setF] = useState({ room_no: "", capacity: 4, monthly_rate: "" });

  const load = useCallback(() => api("/rooms").then(setRooms).catch((e) => setMsg(e.message)), []);
  useEffect(() => { load(); }, [load]);

  // run an action, show the error if any, then refresh
  const run = async (fn) => {
    try { setMsg(""); await fn(); await load(); } catch (e) { setMsg(e.message); }
  };
  const add = () =>
    run(async () => {
      await api("/rooms", "POST", { room_no: f.room_no, capacity: f.capacity, monthly_rate: f.monthly_rate || null });
      setF({ ...f, room_no: "" });
    });

  const slots = rooms.reduce((n, r) => n + r.capacity, 0);
  const used = rooms.reduce((n, r) => n + r.occupied, 0);

  return (
    <div className="category">
      <PageHeading
        eyebrow="Property management"
        title="Rooms and tenants"
        description="Manage room capacity, tenant assignments, and registration availability."
      />
      <div className="stats">
        <div className="card stat"><b>{rooms.length}</b><span>Rooms</span></div>
        <div className="card stat"><b>{used}/{slots}</b><span>Slots occupied</span></div>
        <div className="card stat"><b>{slots - used}</b><span>Vacant slots</span></div>
      </div>

      <div className="card">
        <div className="card-head"><h3>Add a room</h3></div>
        <div className="room-actions">
          <input placeholder="Room no. (e.g. 301)" value={f.room_no} onChange={(e) => setF({ ...f, room_no: e.target.value })} />
          <label>Max tenants
            <input type="number" min="1" max="20" value={f.capacity} onChange={(e) => setF({ ...f, capacity: e.target.value })} />
          </label>
          <input type="number" min="0" placeholder="Monthly rate (optional)" value={f.monthly_rate}
            onChange={(e) => setF({ ...f, monthly_rate: e.target.value })} />
          <button className="btn btn-add" onClick={add}>+ Add room</button>
        </div>
        {msg && <p className="err">{msg}</p>}
      </div>

      {rooms.length === 0 && <p className="muted">No rooms yet. Add your first room above.</p>}
      <div className="room-grid">
        {rooms.map((r) => <RoomCard key={r.id + "-" + r.capacity + "-" + r.occupied} room={r} rooms={rooms} run={run} />)}
      </div>
    </div>
  );
}
