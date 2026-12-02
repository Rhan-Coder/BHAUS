import Rooms from "./Rooms";
import MaintenanceCategory from "./categories/MaintenanceCategory";
import VisitorCategory from "./categories/VisitorCategory";
import PaymentCategory from "./categories/PaymentCategory";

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
      {page === "tenants" && <Rooms />}
      {show("maintenance") && <MaintenanceCategory isAdmin={isAdmin} />}
      {show("visitor") && <VisitorCategory isAdmin={isAdmin} />}
      {show("payment") && <PaymentCategory isAdmin={isAdmin} />}
    </section>
  );
}
