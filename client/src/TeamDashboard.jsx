import { useState, useEffect } from "react";
import { api } from "./api";
import MaintenanceCategory from "./categories/MaintenanceCategory";
import VisitorCategory from "./categories/VisitorCategory";
import PaymentCategory from "./categories/PaymentCategory";

function Tenants() {
  const [list, setList] = useState([]);
  useEffect(() => { api("/tenants").then(setList); }, []);
  return (
    <div className="card">
      <div className="card-head"><h3>Tenants</h3><span className="count">{list.length}</span></div>
      <ul className="list">
        {list.map((t) => (
          <li key={t.id}>
            <div className="info"><strong>{t.full_name}</strong><small>Room {t.room_no} · {t.contact || "no contact"} · @{t.username}</small></div>
          </li>
        ))}
      </ul>
    </div>
  );
}

export default function TeamDashboard({ user, page }) {
  const isAdmin = user.role === "admin";
  const show = (p) => page === "home" || page === p;
  return (
    <section className="dashboard">
      {page === "profile" && (
        <div className="card">
          <h3>Profile</h3>
          <p>{user.full_name}</p>
          <p className="muted">@{user.username} · Room {user.room_no} · {user.contact || "no contact"}</p>
        </div>
      )}
      {page === "tenants" && <Tenants />}
      {show("maintenance") && <MaintenanceCategory isAdmin={isAdmin} />}
      {show("visitor") && <VisitorCategory isAdmin={isAdmin} />}
      {show("payment") && <PaymentCategory isAdmin={isAdmin} />}
    </section>
  );
}
