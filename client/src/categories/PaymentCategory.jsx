import { useState, useEffect } from "react";
import { api } from "../api";
import useRequests from "../useRequests";
import TeamCard from "../TeamCard";
import RowList from "../RowList";
import PageHeading from "../PageHeading";

function BillForm({ onAdd }) {
  const [tenants, setTenants] = useState([]);
  const blank = { tenant_id: "", description: "", amount: "", due_date: "" };
  const [f, setF] = useState(blank);
  const [msg, setMsg] = useState("");
  useEffect(() => { api("/tenants").then(setTenants); }, []);
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });
  const submit = async () => {
    try { await onAdd(f); setF(blank); setMsg(""); } catch (e) { setMsg(e.message); }
  };
  return (
    <div className="form">
      <select value={f.tenant_id} onChange={set("tenant_id")}>
        <option value="">Select tenant...</option>
        {tenants.map((t) => <option key={t.id} value={t.id}>{t.full_name} (Room {t.room_no})</option>)}
      </select>
      <input placeholder="Description (e.g. December rent)" value={f.description} onChange={set("description")} />
      <div className="two">
        <input type="number" min="0" placeholder="Amount (₱)" value={f.amount} onChange={set("amount")} />
        <input type="date" value={f.due_date} onChange={set("due_date")} />
      </div>
      {msg && <p className="err">{msg}</p>}
      <button className="btn btn-add" onClick={submit}>+ Create bill</button>
    </div>
  );
}

export default function PaymentCategory({ isAdmin }) {
  const { items, error, add, act } = useRequests("payments");
  const open = items.filter((i) => i.status !== "Paid");
  const hist = items.filter((i) => i.status === "Paid");
  return (
    <div className="category">
      <PageHeading
        eyebrow="Billing and transactions"
        title="Payments"
        description={isAdmin
          ? "Create bills, review payment proof, and keep transaction records in one place."
          : "Review your balance, submit payment proof, and check verification updates."}
      />
      {error && <p className="err">{error}</p>}
      <div className="card-row">
        <TeamCard title={isAdmin ? "Payments to Review" : "My Payment Status"} count={open.length}>
          {isAdmin && <BillForm onAdd={add} />}
          <RowList type="payments" items={open} isAdmin={isAdmin} act={act} />
        </TeamCard>
        <TeamCard title="Payment History" count={hist.length}>
          <RowList type="payments" items={hist} isAdmin={isAdmin} act={act} />
        </TeamCard>
      </div>
    </div>
  );
}
