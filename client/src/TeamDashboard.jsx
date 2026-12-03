import Rooms from "./Rooms";
import MaintenanceCategory from "./categories/MaintenanceCategory";
import VisitorCategory from "./categories/VisitorCategory";
import PaymentCategory from "./categories/PaymentCategory";
import PageHeading from "./PageHeading";

export default function TeamDashboard({ user, page, notificationError }) {
  const isAdmin = user.role === "admin";
  const firstName = user.full_name?.trim().split(/\s+/)[0] || user.full_name;
  const show = (p) => page === p;
  return (
    <section className="dashboard">
      {notificationError && (
        <p className="err" role="alert">Request updates: {notificationError}</p>
      )}
      {page === "home" && (
        <div className="home-overview">
          <PageHeading
            eyebrow={isAdmin ? "Admin dashboard" : "Tenant dashboard"}
            title={`Welcome, ${firstName}`}
            description={isAdmin
              ? "Use the tabs to manage rooms, maintenance, visitors, and payments."
              : "A simple overview of your boarding house account."}
          />
          <div className="home-overview-grid">
            {!isAdmin && (
              <article className="card home-card">
                <p className="home-card-label">YOUR ROOM</p>
                <h3>{user.room_no ? `Room ${user.room_no}` : "Not assigned"}</h3>
                <p className="muted">
                  {user.room_no
                    ? "Your room assignment."
                    : "Room details will appear here once a room is assigned."}
                </p>
              </article>
            )}
            <article className="card home-card">
              <h3>Account details</h3>
              <p className="muted">Your profile information.</p>
              <dl className="home-details">
                <div><dt>Name</dt><dd>{user.full_name}</dd></div>
                <div><dt>Username</dt><dd>@{user.username}</dd></div>
                <div><dt>Contact number</dt><dd>{user.contact || "Not provided"}</dd></div>
                <div><dt>Account type</dt><dd>{isAdmin ? "Admin" : "Tenant"}</dd></div>
              </dl>
            </article>
            {isAdmin && (
              <article className="card home-card">
                <p className="home-card-label">QUICK GUIDE</p>
                <h3>Each feature has its own tab</h3>
                <p className="muted">
                  Open Rooms, Maintenance, Visitor, or Payment to work with that feature.
                </p>
              </article>
            )}
          </div>
        </div>
      )}
      {page === "profile" && (
        <div className="profile-layout">
          <PageHeading
            eyebrow="Account"
            title="Your profile"
            description="Review the account details associated with your BHAUS tenancy."
          />
          <article className="card profile-card">
            <div className="profile-card-heading">
              <span className="profile-mark" aria-hidden="true">B</span>
              <div>
                <h3>{user.full_name}</h3>
                <p className="muted">@{user.username}</p>
              </div>
            </div>
            <dl className="home-details">
              <div><dt>Room</dt><dd>{user.room_no ? `Room ${user.room_no}` : "Not assigned"}</dd></div>
              <div><dt>Contact number</dt><dd>{user.contact || "Not provided"}</dd></div>
              <div><dt>Account type</dt><dd>{isAdmin ? "Admin" : "Tenant"}</dd></div>
            </dl>
          </article>
        </div>
      )}
      {page === "tenants" && <Rooms />}
      {show("maintenance") && <MaintenanceCategory isAdmin={isAdmin} />}
      {show("visitor") && <VisitorCategory isAdmin={isAdmin} />}
      {show("payment") && <PaymentCategory isAdmin={isAdmin} />}
    </section>
  );
}
