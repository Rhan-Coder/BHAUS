import Homebtn from "./buttons/Homebtn";
import Profilebtn from "./buttons/Profilebtn";
import Tenantsbtn from "./buttons/Tenantsbtn";
import Maintenancebtn from "./buttons/Maintenancebtn";
import Visitorbtn from "./buttons/Visitorbtn";
import Paymentbtn from "./buttons/Paymentbtn";

export default function Sidebar({ user, page, onSelect }) {
  const admin = user.role === "admin";
  const p = (k) => ({ active: page === k, onClick: () => onSelect(k) });
  return (
    <nav className="sidebar">
      <div className="role">{admin ? "Admin" : "Tenant"}</div>
      <Homebtn view={user.role} {...p("home")} />
      {admin ? <Tenantsbtn {...p("tenants")} /> : <Profilebtn {...p("profile")} />}
      <Maintenancebtn {...p("maintenance")} />
      <Visitorbtn {...p("visitor")} />
      <Paymentbtn {...p("payment")} />
    </nav>
  );
}
