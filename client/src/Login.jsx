import { useState } from "react";
import { api } from "./api";

export default function Login({ onLogin }) {
  const [mode, setMode] = useState("login");
  const [f, setF] = useState({ username: "", password: "", full_name: "", room_no: "", contact: "" });
  const [error, setError] = useState("");
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });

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
        <div className="logo">B</div>
        <h2>BHAUS</h2>
        <p className="muted">{mode === "login" ? "Log in to your account" : "Create a tenant account"}</p>
        {mode === "register" && (
          <>
            <input placeholder="Full name *" value={f.full_name} onChange={set("full_name")} />
            <input placeholder="Room number * (e.g. 204)" value={f.room_no} onChange={set("room_no")} />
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
