import { useState } from "react";
import useRequests from "../useRequests";
import TeamCard from "../TeamCard";
import RowList from "../RowList";
import PageHeading from "../PageHeading";

const today = () => new Date().toLocaleDateString("en-CA");

function VisitorForm({ onAdd }) {
  const blank = { visitor_name: "", purpose: "", visit_date: today(), time_in: "", time_out: "", num_guests: 1 };
  const [f, setF] = useState(blank);
  const [msg, setMsg] = useState("");
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });
  const submit = async () => {
    try { await onAdd(f); setF(blank); setMsg(""); } catch (e) { setMsg(e.message); }
  };
  return (
    <div className="form">
      <input placeholder="Visitor's full name" value={f.visitor_name} onChange={set("visitor_name")} />
      <input placeholder="Purpose of visit" value={f.purpose} onChange={set("purpose")} />
      <label>Date of visit
        <input type="date" min={today()} value={f.visit_date} onChange={set("visit_date")} />
      </label>
      <div className="two">
        <label>Time in<input type="time" max="22:00" value={f.time_in} onChange={set("time_in")} /></label>
        <label>Time out<input type="time" max="22:00" value={f.time_out} onChange={set("time_out")} /></label>
      </div>
      <small className="muted">Curfew: visitors must leave by 10:00 PM.</small>
      <label>Number of guests
        <input type="number" min="1" max="10" value={f.num_guests} onChange={set("num_guests")} />
      </label>
      {msg && <p className="err">{msg}</p>}
      <button className="btn btn-add" onClick={submit}>+ Submit visitor request</button>
    </div>
  );
}

export default function VisitorCategory({ isAdmin }) {
  const { items, error, add, act } = useRequests("visitor");
  // open = waiting for review, or approved and still upcoming
  const isOpen = (i) => i.status === "Pending" || (i.status === "Approved" && i.visit_date >= today());
  const open = items.filter(isOpen);
  const hist = items.filter((i) => !isOpen(i));
  return (
    <div className="category">
      <PageHeading
        eyebrow="Guest management"
        title="Visitor requests"
        description={isAdmin
          ? "Review upcoming visits and keep guest schedules organized."
          : "Let the property team know who is visiting and when."}
      />
      {error && <p className="err">{error}</p>}
      <div className="card-row">
        <TeamCard title={isAdmin ? "Visitor Requests to Review" : "My Visitor Requests"} count={open.length}>
          {!isAdmin && <VisitorForm onAdd={add} />}
          <RowList type="visitor" items={open} isAdmin={isAdmin} act={act} />
        </TeamCard>
        <TeamCard title="Visitor History" count={hist.length}>
          <RowList type="visitor" items={hist} isAdmin={isAdmin} act={act} />
        </TeamCard>
      </div>
    </div>
  );
}
