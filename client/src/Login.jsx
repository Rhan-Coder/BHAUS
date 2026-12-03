import { useState, useEffect } from "react";
import { api } from "./api";
import ThemeToggle from "./ThemeToggle";

export default function Login({ onLogin, theme, onToggleTheme }) {
  const [mode, setMode] = useState("login");
  const [f, setF] = useState({ username: "", password: "", full_name: "", room_no: "", contact: "" });
  const [rooms, setRooms] = useState([]);
  const [error, setError] = useState("");
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });

  // rooms that still have a free slot
  useEffect(() => {
    if (mode === "register") api("/auth/rooms").then(setRooms).catch((e) => setError(e.message));
  }, [mode]);

  const submit = async () => {
    try {
      setError("");
      const data = await api("/auth/" + mode, "POST", f);
      onLogin(data.token, data.user);
    } catch (e) { setError(e.message); }
  };

  return (
    <div className="login-wrap">
      <div className="card login">
        <div className="login-top">
          <div className="logo">B</div>
          <ThemeToggle theme={theme} onToggle={onToggleTheme} />
        </div>
        <h2>BHAUS</h2>
        <p className="muted">{mode === "login" ? "Log in to your account" : "Create a tenant account"}</p>
        {mode === "register" && (
          <>
            <input placeholder="Full name *" value={f.full_name} onChange={set("full_name")} />
            <select value={f.room_no} onChange={set("room_no")}>
              <option value="">Select a room *</option>
              {rooms.map((r) => {
                const full = r.occupied >= r.capacity;
                const unavailable = !r.available;
                return (
                  <option key={r.id} value={r.room_no} disabled={full || unavailable}>
                    Room {r.room_no} - {unavailable ? "Unavailable" : full ? "Full" : `${r.capacity - r.occupied} of ${r.capacity} slots free`}
                  </option>
                );
              })}
            </select>
            {rooms.length === 0 && <p className="muted">No rooms yet. The admin needs to add a room first.</p>}
            {rooms.length > 0 && rooms.every((r) => !r.available || r.occupied >= r.capacity) && (
              <p className="err">No rooms are currently available.</p>
            )}
            <input placeholder="Contact number" value={f.contact} onChange={set("contact")} />
          </>
        )}
        <input placeholder="Username" value={f.username} onChange={set("username")} />
        <input type="password" placeholder="Password" value={f.password} onChange={set("password")}
          onKeyDown={(e) => e.key === "Enter" && submit()} />
        {error && <p className="err">{error}</p>}
        <button className="btn btn-add wide" onClick={submit}>{mode === "login" ? "Log in" : "Register"}</button>
        <button className="link" onClick={() => { setError(""); setMode(mode === "login" ? "register" : "login"); }}>
          {mode === "login" ? "New tenant? Create an account" : "Already have an account? Log in"}
        </button>
      </div>
    </div>
  );
}
