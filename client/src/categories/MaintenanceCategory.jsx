import { useState } from "react";
import useRequests from "../useRequests";
import TeamCard from "../TeamCard";
import RowList from "../RowList";
import PageHeading from "../PageHeading";

function MaintenanceForm({ onAdd }) {
  const blank = { title: "", category: "Plumbing", priority: "Medium", description: "" };
  const [f, setF] = useState(blank);
  const [msg, setMsg] = useState("");
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });
  const submit = async () => {
    try { await onAdd(f); setF(blank); setMsg(""); } catch (e) { setMsg(e.message); }
  };
  return (
    <div className="form">
      <input placeholder="Title (e.g. Leaking faucet)" value={f.title} onChange={set("title")} />
      <div className="two">
  <label>Category
    <select value={f.category} onChange={set("category")}>
      <option>Plumbing</option><option>Electrical</option><option>Furniture</option><option>Other</option>
    </select>
  </label>
  <label>Urgency
    <select value={f.priority} onChange={set("priority")}>
      <option>Low</option><option>Medium</option><option>High</option>
    </select>
  </label>
</div>
      <textarea rows="2" placeholder="Describe the problem..." value={f.description} onChange={set("description")} />
      {msg && <p className="err">{msg}</p>}
      <button className="btn btn-add" onClick={submit}>+ Submit request</button>
    </div>
  );
}

export default function MaintenanceCategory({ isAdmin }) {
  const { items, error, add, act } = useRequests("maintenance");
  const open = items.filter((i) => ["Pending", "Ongoing"].includes(i.status));
  const hist = items.filter((i) => !["Pending", "Ongoing"].includes(i.status));
  return (
    <div className="category">
      <PageHeading
        eyebrow="Service requests"
        title="Maintenance"
        description={isAdmin
          ? "Review incoming reports and follow repairs through to completion."
          : "Report a room issue and track updates from the property team."}
      />
      {error && <p className="err">{error}</p>}
      <div className="card-row">
        <TeamCard title={isAdmin ? "Maintenance Requests to Review" : "My Maintenance Requests"} count={open.length}>
          {!isAdmin && <MaintenanceForm onAdd={add} />}
          <RowList type="maintenance" items={open} isAdmin={isAdmin} act={act} />
        </TeamCard>
        <TeamCard title="Maintenance History" count={hist.length}>
          <RowList type="maintenance" items={hist} isAdmin={isAdmin} act={act} />
        </TeamCard>
      </div>
    </div>
  );
}
